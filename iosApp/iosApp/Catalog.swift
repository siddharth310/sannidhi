import Foundation

struct NameTrio: Decodable {
    var te: String?
    var hi: String?
    var en: String?
    var sa: String?
    var iast: String?
}

struct Place: Decodable, Identifiable {
    var id: String { code ?? cityId ?? UUID().uuidString }
    var code: String?
    var cityId: String?
    var name: NameTrio?
    var state: String?

    enum CodingKeys: String, CodingKey { case code, name, state, id }

    init(from decoder: Decoder) throws {
        let box = try decoder.container(keyedBy: CodingKeys.self)
        code = try box.decodeIfPresent(String.self, forKey: .code)
        cityId = try box.decodeIfPresent(String.self, forKey: .id)
        name = try box.decodeIfPresent(NameTrio.self, forKey: .name)
        state = try box.decodeIfPresent(String.self, forKey: .state)
    }
}

struct RashiItem: Decodable, Identifiable {
    var n: Int
    var id: String { String(n) }
    var name: NameTrio
}

struct DeityItem: Decodable, Identifiable {
    var id: String
    var status: String?
    var nameCommon: NameTrio?
    enum CodingKeys: String, CodingKey {
        case id, status
        case nameCommon = "name_common"
    }
}

struct MasterFile: Decodable {
    var states: [Place]
    var cities: [Place]
    var rashis: [RashiItem]
}

enum Catalog {
    static func master() -> MasterFile {
        decode("master", as: MasterFile.self) ?? MasterFile(states: [], cities: [], rashis: [])
    }

    static func deities() -> [DeityItem] {
        decode("deities", as: [DeityItem].self) ?? []
    }

    private static func decode<T: Decodable>(_ name: String, as type: T.Type) -> T? {
        guard let url = Bundle.main.url(forResource: name, withExtension: "json"),
              let data = try? Data(contentsOf: url) else { return nil }
        return try? JSONDecoder().decode(type, from: data)
    }
}

extension NameTrio {
    func pick(_ lang: String) -> String {
        switch lang {
        case "te": return te ?? en ?? iast ?? ""
        case "hi": return hi ?? sa ?? en ?? iast ?? ""
        default: return en ?? iast ?? te ?? ""
        }
    }
}

extension RashiItem {
    func title(_ lang: String) -> String {
        if lang == "te" { return name.te ?? name.iast ?? "" }
        if lang == "hi" { return name.sa ?? name.iast ?? "" }
        return name.iast ?? name.en ?? ""
    }
    func note(_ lang: String) -> String {
        lang == "en" ? (name.en ?? "") : (name.iast ?? "")
    }
}
