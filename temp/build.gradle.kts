// Shared configuration lives in build-logic/ (convention plugins). Loading one here puts the
// Kotlin/Android plugins on the root classpath once, so every module shares the same instance.
plugins {
    id("dream.kmp.android") apply false
}
