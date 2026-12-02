import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var session: PhoneSession
    private var strings: Chrome { Chrome.load(lang: session.lang) }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    HStack(alignment: .center) {
                        Text(strings.text("home_namaskaram"))
                            .font(SannidhiFont.display(28))
                            .foregroundStyle(Palette.homeInk)
                            .lineLimit(1)
                        Spacer(minLength: 12)
                        NavigationLink(value: "profile") {
                            Text(session.personName.isEmpty ? strings.text("your_name") : session.personName)
                                .font(SannidhiFont.body(14))
                                .foregroundStyle(Palette.homeInk)
                                .lineLimit(1)
                                .padding(.horizontal, 16)
                                .frame(minHeight: 56)
                                .background(Palette.homeSurface)
                                .overlay(Capsule().stroke(Palette.homeHair, lineWidth: 1))
                                .clipShape(Capsule())
                        }
                        .buttonStyle(.plain)
                    }
                    .padding(.bottom, 12)
                    Text(strings.text("app_name"))
                        .font(SannidhiFont.display(20))
                        .foregroundStyle(Palette.homeInk)
                        .padding(.top, 16)
                        .padding(.bottom, 8)
                    HStack(spacing: 10) {
                        moduleCard("puja", tint: Palette.tintPuja, title: strings.text("module_puja_script"), note: strings.text("home_puja_sub"))
                        moduleCard("calendar", tint: Palette.tintCal, title: strings.text("module_calendar_script"), note: strings.text("home_cal_sub"))
                    }
                    HStack(spacing: 10) {
                        moduleCard("sankalpam", tint: Palette.tintSank, title: strings.text("module_sankalpam_script"), note: strings.text("home_sank_sub"))
                        moduleCard("stories", tint: Palette.tintStory, title: strings.text("module_stories_script"), note: strings.text("home_katha_live"))
                    }
                    .padding(.top, 10)
                    homeRow("shloka", tint: Palette.tintShloka, title: strings.text("home_shloka_title"), note: strings.text("home_shloka_sub"))
                    homeRow("family", tint: Palette.tintFam, title: strings.text("home_family_title"), note: strings.text("home_family_sub"))
                    homeRow("goodday", tint: Palette.homeSurface, title: strings.text("home_buy_title"), note: strings.text("home_buy_sub"))
                    NavigationLink(value: "sankalpam") {
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(strings.text("my_sadhana")).font(SannidhiFont.display(18)).foregroundStyle(Palette.homeInk)
                                Text(strings.text("begin_sankalpam")).font(SannidhiFont.body(13)).foregroundStyle(Palette.homeMuted)
                            }
                            Spacer()
                            HStack(spacing: 5) {
                                ForEach(0..<5, id: \.self) { _ in
                                    Circle().fill(Palette.green.opacity(0.22)).frame(width: 10, height: 10)
                                }
                            }
                        }
                        .padding(.horizontal, 12)
                        .padding(.vertical, 10)
                        .frame(minHeight: 56)
                        .background(Palette.tintSank)
                        .overlay(RoundedRectangle(cornerRadius: 20).stroke(Palette.homeInk.opacity(0.07), lineWidth: 1))
                        .clipShape(RoundedRectangle(cornerRadius: 20))
                    }
                    .buttonStyle(.plain)
                    .padding(.top, 12)
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)
                .padding(.bottom, 40)
            }
            .background(Palette.homeBase)
            .navigationDestination(for: String.self) { module in
                if module == "profile" {
                    ProfileScreen()
                } else {
                    ModuleScreen(module: module)
                }
            }
        }
    }

    private func moduleCard(_ id: String, tint: Color, title: String, note: String) -> some View {
        NavigationLink(value: id) {
            VStack(alignment: .leading, spacing: 3) {
                Text(title).font(SannidhiFont.display(20)).foregroundStyle(Palette.homeInk).lineLimit(1)
                Text(note).font(SannidhiFont.body(13)).foregroundStyle(Palette.homeMuted).lineLimit(2)
                Spacer(minLength: 0)
            }
            .frame(maxWidth: .infinity, minHeight: 168, alignment: .topLeading)
            .padding(12)
            .background(tint)
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Palette.homeInk.opacity(0.07), lineWidth: 1))
            .clipShape(RoundedRectangle(cornerRadius: 20))
        }
        .buttonStyle(.plain)
    }

    private func homeRow(_ id: String, tint: Color, title: String, note: String) -> some View {
        NavigationLink(value: id) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(SannidhiFont.display(18)).foregroundStyle(Palette.homeInk).lineLimit(2)
                    Text(note).font(SannidhiFont.body(13)).foregroundStyle(Palette.homeMuted).lineLimit(2)
                }
                Spacer()
                Text("›").font(SannidhiFont.display(20)).foregroundStyle(Palette.homeMaroon)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .frame(minHeight: 72)
            .background(tint)
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(Palette.homeInk.opacity(0.07), lineWidth: 1))
            .clipShape(RoundedRectangle(cornerRadius: 20))
        }
        .buttonStyle(.plain)
        .padding(.top, 10)
    }
}

private struct ProfileScreen: View {
    @EnvironmentObject private var session: PhoneSession
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        let strings = Chrome.load(lang: session.lang)
        VStack(spacing: 0) {
            topBar(strings, title: strings.text("your_name"))
            VStack(alignment: .leading, spacing: 12) {
                Text(session.personName.isEmpty ? strings.text("your_name") : session.personName)
                    .font(SannidhiFont.display(32)).foregroundStyle(Palette.homeInk)
                Text(session.lang.uppercased()).font(SannidhiFont.body(18)).foregroundStyle(Palette.homeMuted)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(16)
            Spacer()
        }
        .background(Palette.homeBase)
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .navigationBar)
    }

    private func topBar(_ strings: Chrome, title: String) -> some View {
        ZStack {
            Text(title).font(SannidhiFont.display(20)).foregroundStyle(Palette.homeInk)
            HStack {
                Button { dismiss() } label: {
                    Text("‹  \(strings.text("back"))").font(SannidhiFont.body(18)).foregroundStyle(Palette.homeMaroon)
                }
                Spacer()
                Button(strings.text("home")) { dismiss() }
                    .font(SannidhiFont.body(18))
                    .foregroundStyle(Palette.homeMaroon)
            }
        }
        .padding(.horizontal, 16)
        .frame(height: 64)
    }
}

struct ModuleScreen: View {
    @EnvironmentObject private var session: PhoneSession
    let module: String
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        let strings = Chrome.load(lang: session.lang)
        VStack(spacing: 0) {
            ZStack {
                Text(title(strings)).font(SannidhiFont.display(20)).foregroundStyle(Palette.homeInk).lineLimit(1)
                HStack {
                    Button { dismiss() } label: {
                        Text("‹  \(strings.text("back"))").font(SannidhiFont.body(18)).foregroundStyle(Palette.homeMaroon)
                    }
                    Spacer()
                    Button(strings.text("home")) { dismiss() }
                        .font(SannidhiFont.body(18))
                        .foregroundStyle(Palette.homeMaroon)
                }
            }
            .padding(.horizontal, 16)
            .frame(minHeight: 64)
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text(title(strings)).font(SannidhiFont.display(32)).foregroundStyle(Palette.ink)
                    if module == "puja" {
                        ForEach(shownDeities) { deity in
                            HStack {
                                VStack(alignment: .leading, spacing: 4) {
                                    Text(deity.nameCommon?.pick(session.lang) ?? deity.id)
                                        .font(SannidhiFont.body(18))
                                        .foregroundStyle(Palette.ink)
                                    #if DEBUG
                                    if deity.status == "draft" {
                                        Text("draft").font(SannidhiFont.body(13)).foregroundStyle(Palette.inkSoft)
                                    }
                                    #endif
                                }
                                Spacer()
                            }
                            .padding(16)
                            .frame(minHeight: 56)
                            .background(Palette.surface)
                            .clipShape(RoundedRectangle(cornerRadius: 16))
                        }
                    } else {
                        Text(note(strings)).font(SannidhiFont.body(18)).foregroundStyle(Palette.inkSoft)
                    }
                }
                .padding(16)
            }
        }
        .background(Palette.homeBase)
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .navigationBar)
    }

    private var shownDeities: [DeityItem] {
        #if DEBUG
        Catalog.deities()
        #else
        Catalog.deities().filter { $0.status != "draft" }
        #endif
    }

    private func title(_ strings: Chrome) -> String {
        switch module {
        case "puja": return strings.text("module_puja")
        case "calendar": return strings.text("module_calendar")
        case "sankalpam": return strings.text("module_sankalpam")
        default: return strings.text("module_stories")
        }
    }

    private func note(_ strings: Chrome) -> String {
        switch module {
        case "calendar": return strings.text("home_cal_sub")
        case "sankalpam": return strings.text("home_sank_sub")
        default: return strings.text("home_katha_live")
        }
    }
}
