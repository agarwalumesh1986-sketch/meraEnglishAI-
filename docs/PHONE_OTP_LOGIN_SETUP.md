# Phone number OTP login setup

The Android app now contains a Firebase Phone Authentication login gate. A user must verify a +91 mobile number by SMS before the learning screens open. Firebase keeps the signed-in session across app restarts.

## Project owner setup required before live OTP works

1. Open Firebase Console and create a Firebase project.
2. Add an Android app with package name `com.meraenglishai.app`.
3. The repository already contains `app/google-services.json` for package `com.meraenglishai.app`; the latest build reached Firebase's Google Services processing step. Do not create a second config unless you change Firebase projects. If you replace the Firebase Android app, download its matching `google-services.json` and replace `app/google-services.json`.
4. In Firebase project settings, add the SHA-1 and SHA-256 signing fingerprints for the debug and release signing certificates used by the app.
5. In Firebase Authentication, enable the Phone provider.
6. In Authentication settings, allow SMS regions you intend to serve (for launch in India, allow India).
7. Keep SMS quotas, abuse protection and billing/usage limits configured in Firebase Console. Obtain consent before sending phone numbers to Firebase; Google processes phone numbers for authentication and abuse prevention.
8. Run the Android build again and test with a real phone number or Firebase Console test number.

## Security and release notes

- No OTP is hard-coded or generated locally. Firebase sends and validates the SMS code.
- The app blocks access if Firebase configuration is missing; there is no skip-login path.
- Firebase persists the authenticated session. The app opens the home screen only after Firebase reports a signed-in user.
- The GitHub build deliberately shows a setup-required screen if Firebase configuration is absent. A config file alone does not prove that the Phone provider or India SMS region is enabled in Firebase Console.
- Before Play Store release, add the Play App Signing SHA-1/SHA-256 fingerprints in Firebase as well; debug and upload-key fingerprints alone are not enough if Play App Signing uses a separate certificate.
- Phone-only authentication has account-recovery and SIM-transfer risks. Add a privacy policy and clear consent for SMS verification before launch.
