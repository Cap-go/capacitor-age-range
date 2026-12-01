// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapgoCapacitorAgeRange",
    platforms: [.iOS(.v16)],
    products: [
        .library(
            name: "CapgoCapacitorAgeRange",
            targets: ["AgeRangePlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor.git", from: "9.0.0")
    ],
    targets: [
        .target(
            name: "AgeRangePlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor")
            ],
            path: "ios/Sources/AgeRangePlugin"),
        .testTarget(
            name: "AgeRangePluginTests",
            dependencies: ["AgeRangePlugin"],
            path: "ios/Tests/AgeRangePluginTests")
    ]
)
