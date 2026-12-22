import edu.ustb.sei.mde.eecg.facade.CustomizedMwe2Launcher
import java.io.FileOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.Comparator
import org.eclipse.emf.mwe2.launch.runtime.Mwe2Launcher

class PA19Runner {
	def static void main(String[] args) {
		// ===== Config =====
		val modelName = "deepseek-v4-flash-temp" //GLM-4.7 ,deepseek-v4-flash(思考模式)
		val samples = 1//设置几个例子

		// 方式B：通过 args[0] 指定项目名（PA19/PA20/PA21/PA22）
		val project = if (args !== null && args.size > 0) args.get(0) else "PA19"
		val projectRoot = "E:/E-Workspace/" + project
		val pkg = project.toLowerCase // e.g. "pa19"
		val generatedDir = Paths.get(projectRoot, "src-gen", "edu", pkg)
		// overlay 目录名：PA19->pa199, PA20->pa200, PA21->pa211, PA22->pa222
		val overlayDir = Paths.get(projectRoot, if (project == "PA19") "pa19" else (pkg + project.substring(2) + "0"))
		val overlayFiles = #[
			"Deserializer.java",
			"PipePatterns.java",
			"PipeShape.java",
			"StringUtils.java"
		]

		val originalOut = System.out
		val originalErr = System.err

		for (i : 1..samples) {
			val sampleName = "sample" + i
			val mwePath = Paths.get(projectRoot, "src", sampleName + ".mwe2")
			val mweFile = mwePath.toFile

			val sampleDir = Paths.get(projectRoot, modelName, sampleName)
			val sampleLogPath = sampleDir.resolve(sampleName + ".log")
			val samplePkgDir = sampleDir.resolve(pkg)

			if (!mweFile.exists) {
				originalOut.println('''[WARN] «mwePath» not found, skipping.''')
			} else {
				Files.createDirectories(sampleDir)
				cleanDirectory(generatedDir)
				cleanDirectory(samplePkgDir)

				val logStream = new PrintStream(new FileOutputStream(sampleLogPath.toFile, false))
				try {
					System.setOut(logStream)
					System.setErr(logStream)

					logStream.println('''[INFO] ===== Starting «sampleName».mwe2 =====''')

					val mwe = "file://" + mwePath.toString.replaceAll("\\\\", "/")
					val Mwe2Launcher launcher = new CustomizedMwe2Launcher()
					launcher.run(#[mwe])

					logStream.println('''[INFO] ===== Finished «sampleName».mwe2 =====''')
				} catch (Exception e) {
					logStream.println('''[ERROR] Exception during «sampleName».mwe2: «e.message»''')
					e.printStackTrace(logStream)
				} finally {
					logStream.flush
					logStream.close
					System.setOut(originalOut)
					System.setErr(originalErr)
				}

				// After workflow: overlay handwritten sources into src-gen/edu/<pkg> (replace on conflict)
				for (name : overlayFiles) {
					val src = overlayDir.resolve(name)
					val dst = generatedDir.resolve(name)
					if (Files.exists(src)) {
						Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING)
					} else {
						originalOut.println('''[WARN] overlay file missing: «src»''')
					}
				}

				// Copy final generated Java sources into <modelName>/sample<i>/<pkg> (only .java)
				if (Files.exists(generatedDir)) {
					Files.list(generatedDir).forEach[p |
						if (p.fileName.toString.endsWith(".java")) {
							Files.copy(p, samplePkgDir.resolve(p.fileName), StandardCopyOption.REPLACE_EXISTING)
						}
					]
				} else {
					originalOut.println('''[WARN] generated dir missing: «generatedDir»''')
				}

				originalOut.println('''[INFO] «sampleName».mwe2 done. Log -> «sampleLogPath»''')
			}
		}

		originalOut.println("[INFO] All workflows completed.")
	}

	def static void cleanDirectory(java.nio.file.Path dir) {
		if (Files.exists(dir)) {
			Files.walk(dir)
				.sorted(Comparator.reverseOrder)
				.filter[it != dir]
				.forEach [
					if (Files.isDirectory(it)) {
						Files.delete(it)
					} else {
						Files.delete(it)
					}
				]
		}
		Files.createDirectories(dir)
	}
}
