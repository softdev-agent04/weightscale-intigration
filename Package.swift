// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "SmicWeightscale",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "SmicWeightscale",
            targets: ["SMicWeightScalePlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0")
    ],
    targets: [
        .target(
            name: "SMicWeightScalePlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/SMicWeightScalePlugin"),
        .testTarget(
            name: "SMicWeightScalePluginTests",
            dependencies: ["SMicWeightScalePlugin"],
            path: "ios/Tests/SMicWeightScalePluginTests")
    ]
)