import SwiftUI

@main
struct iOSApp: App {
    init() {
        RevenueCatBootstrap.configure()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}