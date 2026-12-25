import Foundation
import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics

enum AppAnalytics {
    private static var ready = false

    static func start() {
        guard Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil else { return }
        if FirebaseApp.app() == nil {
            FirebaseApp.configure()
        }
        ready = true
    }

    static func event(_ name: String, _ params: [String: String] = [:]) {
        let line = ([name] + params.map { "\($0.key)=\($0.value)" }).joined(separator: " ")
        if ready {
            Crashlytics.crashlytics().log(String(line.prefix(200)))
        }
        guard ready else { return }
        var payload: [String: Any] = [:]
        for (key, value) in params {
            payload[String(key.prefix(40))] = String(value.prefix(100))
        }
        Analytics.logEvent(String(name.prefix(40)), parameters: payload)
    }

    static func record(_ whereName: String, _ message: String) {
        failure(whereName, ReportedError(whereName: whereName, message: message))
    }

    static func failure(_ whereName: String, _ error: Error) {
        guard ready else { return }
        let crash = Crashlytics.crashlytics()
        crash.setCustomValue(String(whereName.prefix(100)), forKey: "where")
        let detail = (error as NSError).localizedDescription
        crash.log("\(String(whereName.prefix(40))): \(String(detail.prefix(140)))")
        crash.record(error: error)
    }
}

private struct ReportedError: LocalizedError {
    var whereName: String
    var message: String
    var errorDescription: String? { "\(whereName): \(message)" }
}
