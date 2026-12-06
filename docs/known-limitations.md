# Known limitations

## AdMob banner can show a labelled test ad

Our code never requests a test ad in a shipped build: `AdMobConstants.testAds`
defaults to false, is set only by the `lampo_test_ads` launch extra, and is not
persisted. The play flavor manifest carries the real app id
`ca-app-pub-9364958832360252~7356580871`.

Google AdMob itself, however, serves creative labelled "Test Ad" while the app
or ad unit is not approved and serving. A user installing the app in that state
sees a placeholder banner that earns nothing.

Consequence: no release build ships until someone looks at the banner on a real
install first. This is a store/account state, not a code bug.
