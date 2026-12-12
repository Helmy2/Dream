import Foundation

enum BridgeError: LocalizedError {
    case unknown
    case message(String)

    var errorDescription: String? {
        switch self {
        case .unknown: "Something went wrong."
        case .message(let text): text
        }
    }
}
