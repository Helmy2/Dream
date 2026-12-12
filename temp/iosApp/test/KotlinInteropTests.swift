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

    func testKotlinEnumIsNativeSwiftEnum() {
        XCTAssertEqual(DateFormatStyle.allCases, [.Short, .Medium, .Long])
    }

    func testKotlinObjectIsCallable() {
        XCTAssertGreaterThan(SystemTimeProvider.shared.nowMillis(), 0)
    }
}
