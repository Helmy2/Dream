"""Splits a Bash command the way a shell would, so the hooks judge what runs, not what is quoted.

A commit message that mentions `git push` is text, not a push; `env X=1 git stash` and `bash -c "git stash"`
are still a stash. Adapted from atlas_android's review gate.
"""
import os
import re
import shlex

SEPARATORS = ";&|()\n"
# Commands that run the command after them, with their options that take a value (sudo -u user git push).
WRAPPERS = {
    "sudo": {"-u", "-g", "-h", "-p", "-C", "-D", "-U", "-r", "-t", "-T"},
    "env": {"-u", "-C", "-S"},
    "xargs": {"-I", "-n", "-P", "-L", "-s", "-E", "-d", "-a"},
    "time": set(),
    "command": set(),
    "nohup": set(),
    "exec": {"-a"},
    "nice": {"-n"},
    "timeout": set(),
}
SHELLS = {"bash", "sh", "zsh", "eval"}


class Unparsable(Exception):
    """A command the lexer cannot split (an unclosed quote)."""


def _split(script):
    lexer = shlex.shlex(script, posix=True, punctuation_chars=SEPARATORS)
    lexer.whitespace = " \t\r"
    lexer.whitespace_split = True
    current = []
    try:
        for token in lexer:
            if token and set(token) <= set(SEPARATORS):
                if current:
                    yield current
                current = []
            else:
                current.append(token)
    except ValueError as error:
        raise Unparsable() from error
    if current:
        yield current


def _without_heredoc_bodies(script):
    delimiter = None
    kept = []
    for line in re.sub(r"\\\n", " ", script).splitlines():
        if delimiter is not None:
            if line.strip() == delimiter:
                delimiter = None
            continue
        match = re.search(r"<<-?\s*['\"]?(\w+)['\"]?", line)
        if match:
            delimiter = match.group(1)
        kept.append(line)
    return "\n".join(kept)


def _unwrap(words, depth):
    """The simple commands `words` runs: wrappers and env assignments dropped, `bash -c` scripts opened."""
    words = [w for w in words if not re.match(r"^\w+=", w)]
    while words and os.path.basename(words[0]) in WRAPPERS:
        options = WRAPPERS[os.path.basename(words[0])]
        timeout = os.path.basename(words[0]) == "timeout"
        words = words[1:]
        while words and words[0].startswith("-"):
            words = words[2:] if words[0] in options else words[1:]
        if timeout and words:
            words = words[1:]  # the duration
        words = [w for w in words if not re.match(r"^\w+=", w)]
    if words and os.path.basename(words[0]) in SHELLS and depth < 3:
        script = words[words.index("-c") + 1] if "-c" in words[:-1] else " ".join(words[1:])
        for inner in commands(script, depth + 1):
            yield inner
        return
    if words:
        yield words


def commands(script, depth=0):
    """Every simple command in `script`, as a word list with the program name first."""
    for words in _split(_without_heredoc_bodies(script)):
        yield from _unwrap(words, depth)


def git_subcommand(words):
    """`push` for `git -C dir push origin x`; None when `words` is not a git command."""
    if not words or os.path.basename(words[0]) != "git":
        return None, []
    rest = words[1:]
    i = 0
    while i < len(rest):
        word = rest[i]
        if word in ("-C", "-c", "--git-dir", "--work-tree", "--namespace", "--exec-path", "--config-env"):
            i += 2
        elif word.startswith("-"):
            i += 1
        else:
            return word, rest[i + 1:]
    return None, []


def redirect_targets(script):
    """Files a script writes with > or >>, quoted or not (best effort; heredoc bodies ignored)."""
    body = _without_heredoc_bodies(script)
    return [m.group(2) for m in re.finditer(r"(?<![0-9&<])(>>?|&>)\s*['\"]?([^\s'\";&|)]+)", body)]
