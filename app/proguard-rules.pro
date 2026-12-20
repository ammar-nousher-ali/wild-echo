# Keep Kotlin enums used via valueOf() in rememberSaveable and JSON parsers
-keepclassmembers enum com.origo.wildecho.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
