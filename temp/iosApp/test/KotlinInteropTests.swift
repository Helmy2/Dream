import XCTest
import SharedCoreDomain

/// Guards the Kotlin Swift export path: if the Build Kotlin phase or the exported API breaks,
/// these fail before any feature bridge does.
final class KotlinInteropTests: XCTestCase {
    func testSealedErrorSwitchesExhaustively() {
        let error: any AppError = AppError.Message(value: "Boom")
        switch error.sealedType() {
        case .message(let message): XCTAssertEqual(message.value.value, "Boom")
        case .unknown: XCTFail("expected .message")
        }
    }

    func testKotlinEnumIsNativeSwiftEnum() {
        XCTAssertEqual(DateFormatStyle.allCases, [.Short, .Medium, .Long])
    }

    func testKotlinObjectIsCallable() {
        XCTAssertGreaterThan(SystemTimeProvider.shared.nowMillis(), 0)
    }
}
