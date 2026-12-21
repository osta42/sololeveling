# Hang on quit at "Saving worlds", 2026-12-21 04:25 (whole-pack test, second sighting)
Two dumps 5 s apart; every other thread idle (Sodium, ScalableLux/Starlight light workers, Streams Reflowing: CPU unchanged between dumps). Server thread:
```
"Server thread" #168 [25068] prio=4 os_prio=-1 cpu=905046.88ms elapsed=1094.79s tid=0x0000024fd9770ab0 nid=25068 runnable  [0x000000bbb44fd000]
   java.lang.Thread.State: RUNNABLE
	at java.util.concurrent.ConcurrentLinkedQueue.offer(java.base@21.0.13/ConcurrentLinkedQueue.java:380)
	at java.util.concurrent.ConcurrentLinkedQueue.add(java.base@21.0.13/ConcurrentLinkedQueue.java:283)
	at net.minecraft.server.level.ChunkMap$$Lambda/0x0000024f32afecc0.execute(minecraft@1.21.1/Unknown Source)
	at java.util.concurrent.CompletableFuture.uniRunNow(java.base@21.0.13/CompletableFuture.java:817)
	at java.util.concurrent.CompletableFuture.uniRunStage(java.base@21.0.13/CompletableFuture.java:803)
	at java.util.concurrent.CompletableFuture.thenRunAsync(java.base@21.0.13/CompletableFuture.java:2236)
	at net.minecraft.server.level.ChunkMap.scheduleUnload(minecraft@1.21.1/ChunkMap.java:506)
	at net.minecraft.server.level.ChunkMap.lambda$scheduleUnload$12(minecraft@1.21.1/ChunkMap.java:508)
	at net.minecraft.server.level.ChunkMap$$Lambda/0x0000024f32afe648.run(minecraft@1.21.1/Unknown Source)
	at java.util.concurrent.CompletableFuture$UniRun.tryFire(java.base@21.0.13/CompletableFuture.java:787)
	at java.util.concurrent.CompletableFuture$Completion.run(java.base@21.0.13/CompletableFuture.java:482)
	at net.minecraft.server.level.ChunkMap.processUnloads(minecraft@1.21.1/ChunkMap.java:492)
	at net.minecraft.server.level.ChunkMap.tick(minecraft@1.21.1/ChunkMap.java:448)
	at net.minecraft.server.level.ServerChunkCache.tick(minecraft@1.21.1/ServerChunkCache.java:326)
	at net.minecraft.server.MinecraftServer.stopServer(minecraft@1.21.1/MinecraftServer.java:616)
	at net.minecraft.client.server.IntegratedServer.stopServer(minecraft@1.21.1/IntegratedServer.java:221)
	at net.minecraft.server.MinecraftServer.runServer(minecraft@1.21.1/MinecraftServer.java:742)
	at net.minecraft.server.MinecraftServer.lambda$spin$2(minecraft@1.21.1/MinecraftServer.java:267)
	at net.minecraft.server.MinecraftServer$$Lambda/0x0000024f3231e4d8.run(minecraft@1.21.1/Unknown Source)
	at java.lang.Thread.runWith(java.base@21.0.13/Thread.java:1596)
	at java.lang.Thread.run(java.base@21.0.13/Thread.java:1583)

```
