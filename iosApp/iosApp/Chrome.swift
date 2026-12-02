import SwiftUI

enum Palette {
    static let maroon = Color(red: 0x7A / 255, green: 0x1F / 255, blue: 0x2B / 255)
    static let gold = Color(red: 0xC7 / 255, green: 0x9A / 255, blue: 0x3E / 255)
    static let ivory = Color(red: 0xFB / 255, green: 0xF4 / 255, blue: 0xE9 / 255)
    static let surface = Color(red: 1, green: 0xFD / 255, blue: 0xF8 / 255)
    static let ink = Color(red: 0x2B / 255, green: 0x1A / 255, blue: 0x1C / 255)
    static let inkSoft = Color(red: 0x6B / 255, green: 0x55 / 255, blue: 0x59 / 255)
    static let skyTop = Color(red: 0xF0 / 255, green: 0xC9 / 255, blue: 0xB4 / 255)
    static let skyBottom = Color(red: 0xF8 / 255, green: 0xE2 / 255, blue: 0xC6 / 255)
    static let hill1 = Color(red: 0xE7 / 255, green: 0xC2 / 255, blue: 0xA6 / 255)
    static let hill2 = Color(red: 0xD9 / 255, green: 0xA5 / 255, blue: 0x8E / 255)
    static let hill4 = Color(red: 0x8E / 255, green: 0x24 / 255, blue: 0x30 / 255)
    static let tintChoice = Color(red: 0xF3 / 255, green: 0xE1 / 255, blue: 0xDF / 255)
    static let homeBase = Color(red: 0xEB / 255, green: 0xDC / 255, blue: 0xC3 / 255)
    static let homeSurface = Color(red: 1, green: 0xF9 / 255, blue: 0xEF / 255)
    static let homeInk = Color(red: 0x26 / 255, green: 0x17 / 255, blue: 0x0F / 255)
    static let homeMuted = Color(red: 0x5A / 255, green: 0x46 / 255, blue: 0x36 / 255)
    static let homeHair = Color(red: 0xD9 / 255, green: 0xC6 / 255, blue: 0xA6 / 255)
    static let homeMaroon = Color(red: 0x7B / 255, green: 0x1F / 255, blue: 0x2B / 255)
    static let homeDeep = Color(red: 0x5A / 255, green: 0x15 / 255, blue: 0x20 / 255)
    static let cream = Color(red: 1, green: 0xF6 / 255, blue: 0xEA / 255)
    static let tintPuja = Color(red: 0xF6 / 255, green: 0xD9 / 255, blue: 0xCF / 255)
    static let tintCal = Color(red: 0xF1 / 255, green: 0xE0 / 255, blue: 0xBE / 255)
    static let tintSank = Color(red: 0xD6 / 255, green: 0xE8 / 255, blue: 0xCF / 255)
    static let tintStory = Color(red: 0xD9 / 255, green: 0xDE / 255, blue: 0xF0 / 255)
    static let tintShloka = Color(red: 0xF8 / 255, green: 0xE6 / 255, blue: 0xB5 / 255)
    static let tintFam = Color(red: 0xF5 / 255, green: 0xD3 / 255, blue: 0xDD / 255)
    static let green = Color(red: 0x2F / 255, green: 0x6A / 255, blue: 0x48 / 255)
}

enum SannidhiFont {
    static func display(_ size: CGFloat) -> Font {
        Font.custom("CormorantGaramond-SemiBold", size: size)
    }
    static func body(_ size: CGFloat) -> Font {
        Font.custom("Inter-Regular", size: size)
    }
}

struct Chrome {
    let values: [String: String]

    func text(_ key: String) -> String { values[key] ?? key }

    func step(_ current: Int, of total: Int) -> String {
        text("step_n_of")
            .replacingOccurrences(of: "%1$d", with: String(current))
            .replacingOccurrences(of: "%2$d", with: String(total))
    }

    static func load(lang: String) -> Chrome {
        let english = read("strings-en")
        let local = lang == "en" ? [:] : read("strings-\(lang)")
        return Chrome(values: english.merging(local) { _, new in new })
    }

    private static func read(_ name: String) -> [String: String] {
        guard let url = Bundle.main.url(forResource: name, withExtension: "xml"),
              let xml = try? String(contentsOf: url, encoding: .utf8) else { return [:] }
        var out: [String: String] = [:]
        let pattern = #"<string name="([^"]+)"[^>]*>(.*?)</string>"#
        guard let regex = try? NSRegularExpression(pattern: pattern, options: [.dotMatchesLineSeparators]) else { return [:] }
        let range = NSRange(xml.startIndex..., in: xml)
        regex.enumerateMatches(in: xml, range: range) { match, _, _ in
            guard let match, let keyRange = Range(match.range(at: 1), in: xml),
                  let valueRange = Range(match.range(at: 2), in: xml) else { return }
            out[String(xml[keyRange])] = String(xml[valueRange])
                .replacingOccurrences(of: "&amp;", with: "&")
                .replacingOccurrences(of: "&lt;", with: "<")
                .replacingOccurrences(of: "&gt;", with: ">")
                .replacingOccurrences(of: "&#39;", with: "'")
                .replacingOccurrences(of: "&apos;", with: "'")
                .trimmingCharacters(in: .whitespacesAndNewlines)
        }
        return out
    }
}

struct BigButton: View {
    let title: String
    var filled: Bool = true
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(title)
                .font(SannidhiFont.display(22))
                .foregroundStyle(filled ? Palette.ivory : Palette.maroon)
                .frame(maxWidth: .infinity, minHeight: 56)
                .background(filled ? Palette.maroon : Color.clear)
                .overlay(RoundedRectangle(cornerRadius: 16).stroke(Palette.maroon, lineWidth: filled ? 0 : 1))
                .clipShape(RoundedRectangle(cornerRadius: 16))
        }
        .buttonStyle(.plain)
    }
}
