import XCTest
import SharedCoreDomain

final class KotlinInteropTests: XCTestCase {
    func testSealedErrorSwitchesExhaustively() {
        let error: any AppError = AppError.Message(value: "Boom")
        switch error.sealedType() {
        case .message(let message): XCTAssertEqual(message.value.value, "Boom")
        case .unknown: XCTFail("expected .message")
        }
    }

    func testKotlinObjectIsShared() {
        let unknown: any AppError = AppError.Unknown.shared
        switch unknown.sealedType() {
        case .unknown: break
        case .message: XCTFail("expected .unknown")
        }
    }
}
