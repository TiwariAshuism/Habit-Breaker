import Foundation

#if canImport(RevenueCat)
import RevenueCat
#endif

/// Loads `RevenueCatPublicAPIKey` from Info.plist (from `REVENUECAT_API_KEY_IOS` via xcconfig).
/// Run `./gradlew syncIosSecretsFromLocalProperties` so `Secrets.xcconfig` is generated from root `local.properties`.
enum RevenueCatBootstrap {
    static func configure() {
        guard
            let key = Bundle.main.object(forInfoDictionaryKey: "RevenueCatPublicAPIKey") as? String,
            !key.isEmpty
        else {
            NSLog(
                "RevenueCat: missing iOS key. Set REVENUECAT_API_KEY_IOS in local.properties, " +
                    "then run ./gradlew syncIosSecretsFromLocalProperties " +
                    "(the Xcode Kotlin build phase runs this automatically)."
            )
            return
        }
        #if canImport(RevenueCat)
        Purchases.logLevel = .warn
        Purchases.configure(withAPIKey: key)
        #else
        NSLog(
            "RevenueCat: key is present but the Swift SDK is not linked. " +
                "In Xcode: File → Add Package Dependencies → " +
                "https://github.com/RevenueCat/purchases-ios-spm"
        )
        #endif
    }
}
