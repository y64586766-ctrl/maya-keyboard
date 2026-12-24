# MAYA KEYBOARD — መጀመሪያ እዚህ ይጀምሩ

## በዚህ ፕሮጀክት ውስጥ ያሉት
- **App name:** MAYA KEYBOARD
- **Logo:** የላክኸው ምስል በApp icon እና በመነሻ ገጽ ተጠቅሟል።
- **Language:** English QWERTY እና የአማርኛ ፊደላት በ7 ገጾች።
- **Numbers:** ቁጥር እና ምልክቶች የተለየ ገጽ።
- **Emoji:** 2,143 Unicode emoji ምልክቶች፣ የemoji ምድቦች እና በLong-press የሚቀመጡ 10 Favorites።
- **Themes:** 105 የተለያዩ themes — 15 Nature, 15 Cars, 15 Football fan themes እና 60 Extra።
- **Customization:** የkey ፊደል መጠን እና የkey ቁመት መቀየሪያ።
- **Offline:** 45 wallpapers (1080×1920) በapp ውስጥ ተካትተዋል። Internet permission አልተጨመረም።

## APK እንዴት ይሠራል?
ይህ የAndroid Studio source project ነው፤ የተጫነ APK ገና አይደለም። በዚህ የሥራ አካባቢ Android SDK እና Gradle ስላልነበሩ እዚህ APK መገንባት አልተቻለም።

1. ZIP ፋይሉን አውርደህ ከፍት።
2. በኮምፒውተር Android Studio ክፈትና `MayaKeyboardAndroid` የሚለውን folder ክፈት።
3. Android SDK Platform 35 እንዲጫን ፍቀድ።
4. **Build → Build APK(s)** ተጫን።
5. የተገነባውን APK በAndroid 6.0/API 23 ወይም ከዚያ በላይ ባለ ስልክ ላይ ጫን።

## Keyboard እንዴት ይነቃል?
1. MAYA KEYBOARD ክፈት።
2. **Enable MAYA KEYBOARD** ተጫንና Android Settings ውስጥ አንቃ።
3. ወደ app ተመለስና **Choose keyboard** ተጫን።
4. MAYA KEYBOARD ምረጥ።
5. በማንኛውም የጽሑፍ ቦታ ላይ ስትጽፍ ከላይ ያለውን 🎨 ተጠቅመህ themes ቀይር።

## GitHub
`.github/workflows/build-android.yml` የAPK build workflow አለ። ፕሮጀክቱን GitHub repository ላይ ከጫንክ በኋላ **Actions** ውስጥ የተሳካ build ውጤትን እንደ `maya-keyboard-debug-apk` artifact ማውረድ ትችላለህ።

## አስፈላጊ የመጀመሪያ ስሪት ገደቦች
- የአማርኛ ፊደል መጻፊያው ቀጥታ የግዕዝ ፊደል ቁልፎች ነው፤ phonetic transliteration, autocorrect ወይም AI prediction ገና አልተጨመረም።
- Football ገጾቹ ከተጫዋቾች ስም ጋር የተሰየሙ ኦሪጅናል ምሳሌያዊ ስዕሎች ናቸው፤ የተጫዋቾቹ እውነተኛ ፎቶዎች አይደሉም።
- የስልኩ emoji font እንደሚደግፈው የአንዳንድ አዳዲስ emoji መልክ ሊለያይ ይችላል።
- Keyboard በጽሑፍ ሲተይብ የቁልፍ ግቤቶችን በአካባቢው ያስተናግዳል፤ ኮዱ ጽሑፍን አይመዘግብም ወይም ወደ Internet አይልክም።
