import SwiftUI

@main
struct SannidhiApp: App {
    @StateObject private var session = PhoneSession()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(session)
                .preferredColorScheme(.light)
        }
    }
}

final class PhoneSession: ObservableObject {
    @Published var onboarded: Bool
    @Published var lang: String
    @Published var stateCode: String
    @Published var cityId: String
    @Published var personName: String
    @Published var rashi: Int?

    private let store = UserDefaults.standard

    init() {
        onboarded = store.bool(forKey: "onboarded")
        let saved = store.string(forKey: "lang")
        if let saved, saved == "te" || saved == "hi" || saved == "en" {
            lang = saved
        } else {
            let tag = Locale.preferredLanguages.first?.prefix(2).description ?? "en"
            lang = (tag == "te" || tag == "hi" || tag == "en") ? tag : "en"
        }
        stateCode = store.string(forKey: "state") ?? ""
        cityId = store.string(forKey: "city") ?? ""
        personName = store.string(forKey: "name") ?? ""
        let raw = store.object(forKey: "rashi") as? Int
        rashi = raw
    }

    func setLang(_ code: String) {
        lang = code
        store.set(code, forKey: "lang")
    }

    func setPlace(state: String, city: String) {
        stateCode = state
        cityId = city
        store.set(state, forKey: "state")
        store.set(city, forKey: "city")
    }

    func setName(_ value: String) {
        personName = value
        store.set(value, forKey: "name")
    }

    func finish(rashi picked: Int?) {
        rashi = picked
        if let picked { store.set(picked, forKey: "rashi") } else { store.removeObject(forKey: "rashi") }
        onboarded = true
        store.set(true, forKey: "onboarded")
    }
}

struct RootView: View {
    @EnvironmentObject private var session: PhoneSession

    var body: some View {
        if session.onboarded {
            HomeView()
        } else {
            OnboardingView()
        }
    }
}
