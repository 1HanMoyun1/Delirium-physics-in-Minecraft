# Corpse persistence acceptance

The opt-in NeoForge 1.21.1 fixture runs in `neoforge/build/persistence-acceptance/` and stays out of the release JAR. Use an isolated directory and bind `server-ip=127.0.0.1` in its `server.properties`. Start a dedicated server only after reviewing and accepting Minecraft’s EULA for that instance. The public build supplies the SDK.

Run the two stages from the repository root, using the same world. Start with a fresh fixture directory or move old markers out of it first.

```powershell
.\gradlew.bat -PpersistenceAcceptance=write runServer
.\gradlew.bat -PpersistenceAcceptance=read runServer
```

Look for `acceptance-write.passed` and `acceptance-restart-and-chunk-reload.passed`. The fixture checks intact and severed corpses at both sizes, including equipment, appearance and lifetime. It saves and stops after each stage.

The `missing-dll` stage expects a deliberately unavailable runtime. Deleting the cached DLL triggers automatic repair. Use the normal SDK cache tests to check repair, and the `failedRestorePreservesTheCorpseSnapshot` GameTest to check preservation after a failed restore.
