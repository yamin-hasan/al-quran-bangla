# আল-কুরআন বাংলা (Apple-Style Lightweight Android App)

লো-এন্ড ফোনের জন্য অপটিমাইজড, সম্পূর্ণ অফলাইন বাংলা কুরআন ও নামাজের সময় অ্যাপ (Kotlin + XML + RecyclerView + SQLite)।

## Android Studio ছাড়াই GitHub দিয়ে ফ্রি APK বানানোর নিয়ম (৩ ধাপ)

1. **GitHub-এ নতুন Repository বানান:**
   - [github.com](https://github.com)-এ লগইন করে **New Repository** তৈরি করুন (যেমন: `al-quran-bangla`)।
2. **এই জিপ ফাইলের ভেতরের সব ফাইল আপলোড করুন:**
   - `.github/workflows/build-apk.yml` ফাইলটি অবশ্যই যেন থাকে।
   - GitHub-এ push বা upload করলেই অটোমেটিক বিল্ড শুরু হয়ে যাবে (প্রয়োজনে **Actions** ট্যাবে গিয়ে **Build Al-Quran Bangla APK → Run workflow** ক্লিক করুন)।
3. **APK ডাউনলোড করুন:**
   - ৩–৫ মিনিট পর সবুজ টিক চিহ্ন (Success) এলে ওই রানটিতে ক্লিক করে নিচে **Artifacts** সেকশন থেকে **`Al-Quran-Bangla-APK`** জিপটি ডাউনলোড করুন—ভেতরেই আপনার রেডি **`app-debug.apk`** পেয়ে যাবেন!

*(নোট: GitHub Actions বিল্ডের সময় অটোমেটিক Google Fonts থেকে **Baloo Da 2** বাংলা ফন্ট ডাউনলোড করে APK-র ভেতরে যুক্ত করে নেবে।)*
