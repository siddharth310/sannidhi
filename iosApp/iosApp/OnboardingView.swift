import SwiftUI

struct OnboardingView: View {
    @EnvironmentObject private var session: PhoneSession
    @State private var step = 0
    @State private var chosenLang: String
    @State private var stateCode = ""
    @State private var query = ""
    @State private var name = ""
    @State private var rashi: Int?
    private let master = Catalog.master()

    init() {
        let tag = Locale.preferredLanguages.first?.prefix(2).description ?? "en"
        _chosenLang = State(initialValue: (tag == "te" || tag == "hi" || tag == "en") ? tag : "en")
    }

    private var chrome: Chrome { Chrome.load(lang: session.lang == "" ? chosenLang : (step == 0 ? chosenLang : session.lang)) }

    var body: some View {
        let strings = chrome
        VStack(spacing: 0) {
            if step == 0 { skyHeader(strings) }
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    if step > 0 { stepHead(strings, number: step + 1) }
                    switch step {
                    case 0: language(strings)
                    case 1: place(strings)
                    case 2: nameStep(strings)
                    default: rashiStep(strings)
                    }
                }
                .padding(16)
            }
            if step == 0 {
                BigButton(title: strings.text("continue_action")) {
                    session.setLang(chosenLang)
                    step = 1
                }
                .padding(16)
            }
        }
        .background(Palette.ivory)
    }

    private func skyHeader(_ strings: Chrome) -> some View {
        ZStack {
            LinearGradient(colors: [Palette.skyTop, Palette.skyBottom], startPoint: .top, endPoint: .bottom)
            VStack {
                Spacer()
                Palette.hill1.frame(height: 48)
            }
            VStack {
                Spacer()
                HStack {
                    Capsule().fill(Palette.hill2).frame(width: 72, height: 36).padding(.leading, 24)
                    Spacer()
                    Capsule().fill(Palette.hill4).frame(width: 56, height: 28).padding(.trailing, 36)
                }
            }
            Text(strings.text("app_name"))
                .font(SannidhiFont.display(32))
                .foregroundStyle(Palette.maroon)
        }
        .frame(height: 180)
    }

    private func stepHead(_ strings: Chrome, number: Int) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Button { step -= 1 } label: {
                Text("‹  \(strings.text("back"))")
                    .font(SannidhiFont.body(15))
                    .foregroundStyle(Palette.maroon)
                    .frame(minHeight: 56, alignment: .leading)
            }
            .buttonStyle(.plain)
            HStack(spacing: 8) {
                ForEach(0..<4, id: \.self) { index in
                    Capsule()
                        .fill(index == number - 1 ? Palette.maroon : (index < number - 1 ? Palette.gold : Palette.gold.opacity(0.35)))
                        .frame(height: 4)
                }
            }
            Text(strings.step(number, of: 4))
                .font(SannidhiFont.body(15))
                .foregroundStyle(Palette.inkSoft)
        }
    }

    private func language(_ strings: Chrome) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(strings.step(1, of: 4)).font(SannidhiFont.body(15)).foregroundStyle(Palette.inkSoft)
            Text(strings.text("onboarding_language")).font(SannidhiFont.display(32)).foregroundStyle(Palette.ink)
            Text(strings.text("onboarding_language_hint")).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
            langTile("te", title: strings.text("lang_te"), note: strings.text("lang_te_note"))
            langTile("hi", title: strings.text("lang_hi"), note: strings.text("lang_hi_note"))
            langTile("en", title: strings.text("lang_en"), note: strings.text("lang_en_note"))
        }
    }

    private func langTile(_ code: String, title: String, note: String) -> some View {
        Button { chosenLang = code } label: {
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text(title).font(SannidhiFont.display(22)).foregroundStyle(Palette.ink)
                    Text(note).font(SannidhiFont.body(16)).foregroundStyle(Palette.inkSoft)
                }
                Spacer()
                if chosenLang == code {
                    Text("✓").font(SannidhiFont.body(16)).foregroundStyle(Palette.ivory)
                        .frame(width: 28, height: 28).background(Palette.maroon).clipShape(Circle())
                }
            }
            .padding(16)
            .frame(minHeight: 72)
            .background(Palette.surface)
            .overlay(RoundedRectangle(cornerRadius: 24).stroke(chosenLang == code ? Palette.maroon : Palette.gold, lineWidth: chosenLang == code ? 2 : 1))
            .clipShape(RoundedRectangle(cornerRadius: 24))
        }
        .buttonStyle(.plain)
    }

    private func place(_ strings: Chrome) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(strings.text("onboarding_place")).font(SannidhiFont.display(32)).foregroundStyle(Palette.ink)
            if stateCode.isEmpty {
                Text(strings.text("choose_state")).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
                ForEach(master.states) { state in
                    choice(state.name?.pick(session.lang) ?? state.code ?? "") { stateCode = state.code ?? "" }
                }
            } else {
                Text(strings.text("choose_city")).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
                TextField(strings.text("search_city"), text: $query)
                    .font(SannidhiFont.body(18))
                    .padding(16)
                    .frame(minHeight: 56)
                    .background(Palette.surface)
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                ForEach(filteredCities) { city in
                    choice(city.name?.pick(session.lang) ?? city.cityId ?? "") {
                        session.setPlace(state: stateCode, city: city.cityId ?? "")
                        step = 2
                    }
                }
            }
        }
    }

    private var filteredCities: [Place] {
        master.cities.filter { $0.state == stateCode }.filter { city in
            let name = city.name?.pick(session.lang) ?? ""
            return query.isEmpty || name.localizedCaseInsensitiveContains(query)
                || (city.name?.te ?? "").contains(query)
                || (city.name?.hi ?? "").contains(query)
                || (city.name?.en ?? "").localizedCaseInsensitiveContains(query)
        }
    }

    private func nameStep(_ strings: Chrome) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(strings.text("onboarding_name")).font(SannidhiFont.display(32)).foregroundStyle(Palette.ink)
            Text(strings.text("onboarding_name_hint")).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
            TextField("", text: $name)
                .font(SannidhiFont.body(18))
                .padding(16)
                .frame(minHeight: 56)
                .background(Palette.surface)
                .clipShape(RoundedRectangle(cornerRadius: 16))
            BigButton(title: strings.text("continue_action")) {
                session.setName(name.trimmingCharacters(in: .whitespaces))
                step = 3
            }
            BigButton(title: strings.text("skip"), filled: false) {
                session.setName("")
                name = ""
                step = 3
            }
        }
    }

    private func rashiStep(_ strings: Chrome) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(strings.text("onboarding_rashi")).font(SannidhiFont.display(32)).foregroundStyle(Palette.ink)
            Text(strings.text("optional_mark")).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
            Text(strings.text("onboarding_rashi_note")).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 3), spacing: 8) {
                ForEach(master.rashis, id: \.n) { item in
                    Button { rashi = item.n } label: {
                        VStack(spacing: 4) {
                            Text(item.title(session.lang)).font(SannidhiFont.body(16)).foregroundStyle(Palette.ink).multilineTextAlignment(.center)
                            Text(item.note(session.lang)).font(SannidhiFont.body(13)).foregroundStyle(Palette.inkSoft).multilineTextAlignment(.center)
                        }
                        .frame(maxWidth: .infinity, minHeight: 72)
                        .padding(8)
                        .background(Palette.surface)
                        .overlay(RoundedRectangle(cornerRadius: 16).stroke(rashi == item.n ? Palette.maroon : Palette.gold, lineWidth: rashi == item.n ? 2 : 1))
                    }
                    .buttonStyle(.plain)
                }
            }
            BigButton(title: strings.text("i_dont_know_skip"), filled: false) { session.finish(rashi: nil) }
            BigButton(title: strings.text("finish_action")) { session.finish(rashi: rashi) }
        }
    }

    private func choice(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(SannidhiFont.body(18))
                .foregroundStyle(Palette.ink)
                .frame(maxWidth: .infinity, minHeight: 56, alignment: .leading)
                .padding(.horizontal, 16)
                .background(Palette.tintChoice)
                .clipShape(RoundedRectangle(cornerRadius: 16))
        }
        .buttonStyle(.plain)
    }
}
