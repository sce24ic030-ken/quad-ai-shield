# Quad AI Shield release rules.
# Compose and the AndroidX libraries ship their own consumer rules.
# Keep the pure-Kotlin data layer intact so R8 does not rename model fields
# used by the JSON parser.
-keep class com.quadai.shield.data.** { *; }
