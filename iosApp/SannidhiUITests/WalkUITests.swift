import XCTest

/// Walks the same path a person uses: language, place, name, rāśi, then each home door.
final class WalkUITests: XCTestCase {
    private let app = XCUIApplication()
    private var problems: [String] = []

    override func setUp() {
        continueAfterFailure = true
        app.launch()
    }

    func testOnboardingThenEachDoor() {
        if waitLabel("Namaskāram", 6) {
            save("06-home")
        } else {
            note(waitLabel("Continue", 20), "language Continue")
            save("01-language")
            tapLabel("Continue")

            note(waitLabel("Where do you live?", 15), "place step")
            save("02-place")
            tapLabel("Andhra Pradesh")

            note(waitLabel("Choose your city", 12), "city step")
            save("03-city")
            tapLabel("Vijayawada")

            note(waitLabel("Your name", 12), "name step")
            save("04-name")
            tapLabel("Skip")

            note(waitLabel("I don't know · skip", 12), "rashi step")
            save("05-rashi")
            tapLabel("I don't know · skip")

            note(waitLabel("Namaskāram", 20), "home")
            save("06-home")
        }

        let doors = [
            ("pūjā", "07-puja"),
            ("pañcāṅgam", "08-calendar"),
            ("saṅkalpam", "09-sankalpam"),
            ("kathā", "10-stories"),
            ("Shloka for today", "11-shloka"),
            ("Kuṭumbam", "12-family"),
            ("Buy something important", "13-good-day"),
        ]
        for (label, file) in doors {
            if !waitLabel("Namaskāram", 2) {
                _ = tapBack()
                _ = waitLabel("Namaskāram", 8)
            }
            var opened = tapVisible(label)
            if !opened {
                app.swipeUp()
                Thread.sleep(forTimeInterval: 0.4)
                opened = tapVisible(label)
            }
            let arrived = waitLabel("‹ Back", 8) || waitLabel("←  Back", 1) || waitLabel("‹  Back", 1)
            Thread.sleep(forTimeInterval: 0.6)
            save(file)
            note(opened && arrived, "open \(label)")
            if !tapBack() { problems.append("no Back after \(label)") }
            _ = waitLabel("Namaskāram", 8)
        }
        save("14-back-home")
        deeper("pūjā", "Gaṇeśa", "16-ganesha")
        deeper("saṅkalpam", "Start a japam", "17-start-japam")
        deeper("kathā", "Gaṇeśa", "18-ganesha-stories")
        XCTAssertTrue(problems.isEmpty, problems.joined(separator: "\n----\n"))
    }

    func testStoryPlayer() {
        XCTAssertTrue(waitLabel("Namaskāram", 20), "home did not open")
        XCTAssertTrue(tapVisible("kathā"), "stories door")
        XCTAssertTrue(waitLabel("Stories", 8), "stories list")
        XCTAssertTrue(tapVisible("Gaṇeśa"), "ganesha stories")
        Thread.sleep(forTimeInterval: 1.0)
        XCTAssertTrue(tapVisible("How Gaṇapayya got his elephant head"), "story card")
        Thread.sleep(forTimeInterval: 8.0)
        save("19-story")
        XCTAssertTrue(waitLabel("×  Close", 4) || waitLabel("Close", 1), app.debugDescription)
    }

    private func deeper(_ door: String, _ next: String, _ file: String) {
        if !waitLabel("Namaskāram", 2) {
            _ = tapBack()
            _ = waitLabel("Namaskāram", 6)
        }
        guard tapVisible(door) else {
            problems.append("deeper door \(door)")
            return
        }
        guard waitLabel("‹ Back", 8) || waitLabel("←  Back", 1) else {
            problems.append("deeper \(door) did not open")
            return
        }
        if tapVisible(next) {
            Thread.sleep(forTimeInterval: 1.2)
            save(file)
        } else {
            problems.append("could not open \(next)")
            save(file + "-missing")
        }
        _ = tapBack()
        Thread.sleep(forTimeInterval: 0.4)
        _ = tapBack()
        _ = waitLabel("Namaskāram", 8)
    }

    @discardableResult
    private func tapLabel(_ label: String) -> Bool {
        tapVisible(label)
    }

    /// Taps the on-screen control. A normal XCUI tap was being eaten by the home scroll.
    private func tapVisible(_ label: String) -> Bool {
        let hits = app.descendants(matching: .any).matching(
            NSPredicate(format: "label == %@ OR label BEGINSWITH %@", label, label)
        )
        guard hits.firstMatch.waitForExistence(timeout: 3) else { return false }
        let window = app.windows.firstMatch
        for index in 0..<hits.count {
            let element = hits.element(boundBy: index)
            let frame = element.frame
            let onScreen = frame.width > 40 && frame.height > 36 && frame.minY > 40 && frame.maxY < 860
            if !onScreen { continue }
            window.coordinate(withNormalizedOffset: CGVector(
                dx: frame.midX / window.frame.width,
                dy: frame.midY / window.frame.height
            )).tap()
            return true
        }
        return false
    }

    private func tapBack() -> Bool {
        let hits = app.buttons.matching(NSPredicate(format: "label CONTAINS 'Back'"))
        guard hits.firstMatch.waitForExistence(timeout: 2) else { return false }
        let window = app.windows.firstMatch
        let frame = hits.firstMatch.frame
        guard frame.width > 20 else { return false }
        window.coordinate(withNormalizedOffset: CGVector(
            dx: frame.midX / window.frame.width,
            dy: frame.midY / window.frame.height
        )).tap()
        return true
    }

    private func match(_ label: String) -> XCUIElement {
        let predicate = NSPredicate(format: "label == %@ OR label BEGINSWITH %@", label, label)
        return app.descendants(matching: .any).matching(predicate).firstMatch
    }

    private func waitLabel(_ label: String, _ seconds: TimeInterval) -> Bool {
        match(label).waitForExistence(timeout: seconds)
    }

    private func note(_ ok: Bool, _ what: String) {
        if !ok {
            problems.append("missing \(what)\n\(String(app.debugDescription.prefix(1800)))")
        }
    }

    private func save(_ name: String) {
        let png = XCUIScreen.main.screenshot().pngRepresentation
        try? png.write(to: URL(fileURLWithPath: "/tmp/sannidhi-\(name).png"))
        try? app.debugDescription.write(
            to: URL(fileURLWithPath: "/tmp/sannidhi-\(name).txt"),
            atomically: true,
            encoding: .utf8
        )
    }
}
