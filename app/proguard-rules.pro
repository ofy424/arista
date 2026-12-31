# Keep Room entities/DAOs and ML Kit models intact
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public <init>();
}
