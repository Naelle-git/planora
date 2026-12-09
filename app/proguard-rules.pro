# Règles R8/ProGuard pour la version « release » de Planora.
# Room, WorkManager et Compose fournissent leurs propres règles ; rien de spécial n'est requis ici.
# On retire les journaux de débogage de la version publiée (programmation sécurisée).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
