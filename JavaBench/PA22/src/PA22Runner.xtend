import edu.ustb.sei.mde.eecg.facade.CustomizedMwe2Launcher
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.Comparator

class PA22Runner {
	def static void main(String[] args) {
		// ===== Config =====
		val modelName = "gpt-5.4-mini-token"
		val projectDir = "PA22"
		val pkg = "pa22"

		val sourceWorkspaceRoot = Paths.get("E:/E-Workspace")
		val targetWorkspaceRoot = Paths.get("C:/Users/Zeqing/OneDrive/2025-USTB/iecoregen/E-Workspace")
		val sourceBaseDir = sourceWorkspaceRoot.resolve(projectDir)
		val targetBaseDir = targetWorkspaceRoot.resolve(projectDir)

		val generatedDir = sourceBaseDir.resolve("src-gen").resolve("edu").resolve(pkg)
		val overlayDir = targetBaseDir.resolve("pa22")
		val overlayFiles = #[
			"NotImplementedException.java",
			"ShouldNotReachException.java",
			"Sokoban.java",
			"SokobanGameFactory.java",
			"StringResources.java"
		]
		val logPath = sourceBaseDir.resolve("Logs").resolve("log.txt")

		for (i : 1..3) {
			val sampleName = "sample" + i
			val sampleDir = targetBaseDir.resolve(modelName).resolve(sampleName)
			val samplePkgDir = sampleDir.resolve(pkg)

			println("======================================")
			println("[" + modelName + "] 正在启动 " + sampleName + ".mwe2...")
			println("======================================")

			Files.createDirectories(sampleDir)
			cleanDirectory(generatedDir)
			cleanDirectory(samplePkgDir)

			// 启动后台线程：2分钟后自动拷贝 overlay 文件（不等 MWE2 执行完成）
			new Thread([|
				Thread.sleep(1 * 30 * 1000)
				for (name : overlayFiles) {
					val src = overlayDir.resolve(name)
					val dst = generatedDir.resolve(name)
					if (Files.exists(src)) {
						Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING)
						println("[Overlay-Timer] 已拷贝: " + name)
					} else {
						println("[Overlay-Timer] [WARN] overlay file missing: " + src)
					}
				}
				println("[Overlay-Timer] overlay 文件拷贝完成")
			]).start

			// 启动 mwe2 文件（同步阻塞，等待执行完成）
			val mwe = resolveMwe2Uri(sampleName + ".mwe2")
			val launcher = new CustomizedMwe2Launcher()
			launcher.run(#[mwe])

			println(sampleName + ".mwe2 启动完成")

			// 拷贝生成的 .java 文件到目标目录
			if (Files.exists(generatedDir)) {
				Files.list(generatedDir).forEach[p |
					if (p.fileName.toString.endsWith(".java")) {
						Files.copy(p, samplePkgDir.resolve(p.fileName), StandardCopyOption.REPLACE_EXISTING)
					}
				]
			} else {
				println("[WARN] generated dir missing: " + generatedDir)
			}

			// 拷贝日志文件
			if (Files.exists(logPath)) {
				Files.copy(logPath, sampleDir.resolve("log.txt"), StandardCopyOption.REPLACE_EXISTING)
				println("日志拷贝完成：" + logPath)
			} else {
				println("警告：日志文件不存在，跳过拷贝：" + logPath)
			}

			println()
		}

		println("======================================")
		println("[" + modelName + "]所有任务完成！")
		println("======================================")
	}

	def static void cleanDirectory(java.nio.file.Path dir) {
		if (Files.exists(dir)) {
			Files.walk(dir)
				.sorted(Comparator.reverseOrder)
				.filter[it != dir]
				.forEach[Files.delete(it)]
		}
		Files.createDirectories(dir)
	}

	/**
	 * sampleX.mwe2 和 Runner 放在同一个源码目录下。
	 * 优先按 classpath 解析；如果直接从工程目录运行，则回退到 src/sampleX.mwe2。
	 */
	def static String resolveMwe2Uri(String fileName) {
		val resource = PA22Runner.getResource("/" + fileName)
		if (resource !== null) {
			return resource.toURI.toString
		}
		val sourceFile = Paths.get("src", fileName)
		if (Files.exists(sourceFile)) {
			return sourceFile.toUri.toString
		}
		return Paths.get(fileName).toUri.toString
	}
}
