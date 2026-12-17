#
# To learn more about a Podspec see http://guides.cocoapods.org/syntax/podspec.html.
#
Pod::Spec.new do |s|
  s.name             = 'amadioha_device_intelligence'
  s.version          = '0.1.0'
  s.summary          = 'Amadioha Flutter device-intelligence SDK'
  s.description      = <<-DESC
Native Flutter bridge over the Amadioha device-intelligence contract for /get-risk.
                       DESC
  s.homepage         = 'https://github.com/insane-labs-org/amadioha-flutter-device-intelligence'
  s.license          = { :file => '../LICENSE' }
  s.author           = { 'Insane Labs' => 'engineering@insanelabs.io' }
  s.source           = { :path => '.' }
  s.source_files = 'Classes/**/*'
  s.dependency 'Flutter'
  s.platform = :ios, '13.0'
  s.frameworks = 'Network', 'CoreTelephony', 'Security'

  s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES', 'EXCLUDED_ARCHS[sdk=iphonesimulator*]' => 'i386' }
  s.swift_version = '5.0'
end
