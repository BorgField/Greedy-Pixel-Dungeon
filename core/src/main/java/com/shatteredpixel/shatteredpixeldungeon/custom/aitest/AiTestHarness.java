package com.shatteredpixel.shatteredpixeldungeon.custom.aitest;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageType;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 引擎内 AI 测试驱动：真实 libGDX 窗口（默认隐藏）里跑脚本化场景，产出机器可读 JSON 报告。
 *
 * 启用方式（见 desktop/build.gradle 的 aitest 任务）：
 *   -Dshpd.aitest=boot|gen
 *   -Dshpd.aitest.out=<报告路径>
 *   -Dshpd.aitest.timeoutSec=90
 *
 * 环境未启用时所有方法几乎零开销。只允许在渲染线程调用 tick()。
 */
public final class AiTestHarness {

	public static final String PROP_SCENARIO = "shpd.aitest";
	public static final String PROP_OUT = "shpd.aitest.out";
	public static final String PROP_HOME = "shpd.aitest.home";
	public static final String PROP_TIMEOUT = "shpd.aitest.timeoutSec";

	private static final class Check {
		final String name;
		final boolean ok;
		final String detail;

		Check(String name, boolean ok, String detail) {
			this.name = name;
			this.ok = ok;
			this.detail = detail;
		}
	}

	private static final int PHASE_WAIT_SCENE = 0;
	private static final int PHASE_WAIT_TITLE = 1;
	private static final int PHASE_RUN = 2;

	private static boolean active;
	private static boolean done;
	private static String scenario = "";
	private static String outPath = "";
	private static long timeoutMs = 60_000L;
	private static long startMs;
	private static int frames;
	private static int phaseFrames;
	private static int phase = PHASE_WAIT_SCENE;
	private static int stableFrames;
	private static Class<?> stableScene;
	private static int exitCode;

	private static final List<Check> checks = new ArrayList<>();
	private static final List<String> errors = new ArrayList<>();

	private AiTestHarness() {
	}

	public static boolean isActive() {
		return active;
	}

	/** 由 ShatteredPixelDungeon.create() 调用。 */
	public static void onGameCreate() {
		String prop = System.getProperty(PROP_SCENARIO);
		if (prop == null || prop.trim().isEmpty()) {
			return;
		}
		active = true;
		done = false;
		exitCode = 0;
		scenario = prop.trim();
		outPath = System.getProperty(PROP_OUT, "aitest-report.json");
		try {
			timeoutMs = Long.parseLong(System.getProperty(PROP_TIMEOUT, "60")) * 1000L;
		} catch (NumberFormatException e) {
			timeoutMs = 60_000L;
		}
		startMs = System.currentTimeMillis();
		log("start scenario=" + scenario + " out=" + outPath + " timeoutMs=" + timeoutMs);
	}

	/** 由 ShatteredPixelDungeon.update() 每帧调用。 */
	public static void tick() {
		if (!active || done) {
			return;
		}
		frames++;
		phaseFrames++;
		try {
			if (System.currentTimeMillis() - startMs > timeoutMs) {
				check("timeout." + timeoutMs + "ms", false,
						"scenario did not finish in time; scene=" + sceneName() + " phase=" + phase);
				finish();
				return;
			}

			Scene scene = Game.scene();
			if (scene == null || Game.switchingScene()) {
				stableFrames = 0;
				stableScene = null;
				return;
			}
			if (scene.getClass() != stableScene) {
				stableScene = scene.getClass();
				stableFrames = 0;
			}
			stableFrames++;

			switch (phase) {
				case PHASE_WAIT_SCENE:
					waitFirstScene(scene);
					break;
				case PHASE_WAIT_TITLE:
					waitTitleScene(scene);
					break;
				case PHASE_RUN:
					runScenario(scene);
					break;
				default:
					finish();
			}
		} catch (Throwable t) {
			errors.add("harness exception: " + stack(t));
			finish();
		}
	}

	/** 由 ShatteredPixelDungeon.logException() 调用，捕获引擎内上报的所有异常。 */
	public static void onException(Throwable tr) {
		if (!active || tr == null) {
			return;
		}
		errors.add("uncaught exception: " + stack(tr));
	}

	/** 进程退出码：0 全过，1 有失败/异常。 */
	public static int exitCode() {
		return exitCode;
	}

	private static void waitFirstScene(Scene scene) {
		if (!(scene instanceof PixelScene) || stableFrames < 20) {
			return;
		}
		check("scene.ready", true, "scene=" + scene.getClass().getSimpleName()
				+ " frames=" + frames + " size=" + Game.width + "x" + Game.height);
		phase = PHASE_RUN;
		phaseFrames = 0;
	}

	private static void waitTitleScene(Scene scene) {
		if (!(scene instanceof TitleScene) || stableFrames < 15) {
			return;
		}
		check("scene.title", true, "TitleScene ready in " + (frames) + " frames");
		phase = PHASE_RUN;
		phaseFrames = 0;
	}

	private static void runScenario(Scene scene) {
		if ("boot".equals(scenario)) {
			if (phaseFrames == 1) {
				if (!(scene instanceof TitleScene)) {
					Game.switchScene(TitleScene.class);
					phase = PHASE_WAIT_TITLE;
					phaseFrames = 0;
					return;
				}
			}
		}

		if ("boot".equals(scenario)) {
			bootChecks();
			finish();
		} else if ("gen".equals(scenario)) {
			genChecks();
			finish();
		} else {
			errors.add("unknown scenario: " + scenario);
			finish();
		}
	}

	private static void bootChecks() {
		check("render.size", Game.width > 0 && Game.height > 0,
				"width=" + Game.width + " height=" + Game.height);

		String title = Messages.get(TitleScene.class, "enter");
		check("messages.loaded", title != null && !title.isEmpty() && !title.startsWith("Ms:"),
				"TitleScene.enter=" + title);

		check("gdx.available", Gdx.app != null && Gdx.gl != null, "app=" + (Gdx.app != null));
	}

	private static void genChecks() {
		// DamageType 枚举的静态初始化依赖 GL 资源（FloatingText），只能在这里验证
		DamageType[] types = DamageType.values();
		boolean typesOk = types.length > 0;
		int badIcon = 0;
		for (DamageType t : types) {
			if (t == null) {
				typesOk = false;
				continue;
			}
			// icon 是 FloatingText 图标序号（0 是合法值 PHYS_DMG）；负值/越界视为坏定义
			if (t.icon < 0 || t.icon > 64) {
				badIcon++;
			}
		}
		check("damageType.enum", typesOk && badIcon == 0,
				"count=" + types.length + " badIcon=" + badIcon);

		int floors = 5;
		try {
			SPDSettings.customSeed("AI-TEST-1");
			Dungeon.hero = null;
			Dungeon.daily = Dungeon.dailyReplay = false;
			Dungeon.initSeed();
			GamesInProgress.selectedClass = HeroClass.WARRIOR;
			Dungeon.init();
			check("dungeon.init", Dungeon.hero != null && Dungeon.depth == 1,
					"hero=" + (Dungeon.hero != null) + " depth=" + Dungeon.depth);

			for (int i = 0; i < floors; i++) {
				int depth = i + 1;
				Dungeon.depth = depth;
				Level level = Dungeon.newLevel();
				boolean ok = level != null
						&& level.length() > 0
						&& level.entrance >= 0
						&& level.exit >= 0;
				String detail = ok
						? "depth=" + depth + " class=" + level.getClass().getSimpleName()
								+ " length=" + level.length()
								+ " entrance=" + level.entrance + " exit=" + level.exit
						: "depth=" + depth + " level=" + level;
				check("gen.depth" + depth, ok, detail);
			}
		} catch (Throwable t) {
			errors.add("gen threw: " + stack(t));
			check("gen.completed", false, "exception during generation");
		}
	}

	private static void check(String name, boolean ok, String detail) {
		checks.add(new Check(name, ok, detail));
		log((ok ? "PASS " : "FAIL ") + name + (detail == null ? "" : " :: " + detail));
	}

	private static void finish() {
		if (done) {
			return;
		}
		done = true;

		if (!errors.isEmpty()) {
			check("no.errors", false, "errors=" + errors.size());
		} else {
			check("no.errors", true, "errors=0");
		}

		boolean passed = errors.isEmpty();
		for (Check c : checks) {
			if (!c.ok) {
				passed = false;
				break;
			}
		}
		exitCode = passed ? 0 : 1;

		long elapsed = System.currentTimeMillis() - startMs;
		String json = buildReport(passed, elapsed);
		try {
			File out = new File(outPath).getAbsoluteFile();
			File parent = out.getParentFile();
			if (parent != null && !parent.exists()) {
				parent.mkdirs();
			}
			OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(out), "UTF-8");
			try {
				w.write(json);
			} finally {
				w.close();
			}
			log("report written: " + out.getAbsolutePath());
		} catch (Throwable t) {
			System.err.println("[aitest] failed to write report: " + stack(t));
			exitCode = 1;
		}
		log((passed ? "PASSED" : "FAILED") + " scenario=" + scenario
				+ " frames=" + frames + " elapsedMs=" + elapsed);
		if (Gdx.app != null) {
			Gdx.app.exit();
		}
	}

	private static String buildReport(boolean passed, long elapsed) {
		StringBuilder sb = new StringBuilder();
		sb.append("{\n");
		sb.append("  \"scenario\": ").append(q(scenario)).append(",\n");
		sb.append("  \"passed\": ").append(passed).append(",\n");
		sb.append("  \"frames\": ").append(frames).append(",\n");
		sb.append("  \"elapsedMs\": ").append(elapsed).append(",\n");
		sb.append("  \"scene\": ").append(q(sceneName())).append(",\n");
		sb.append("  \"checks\": [\n");
		for (int i = 0; i < checks.size(); i++) {
			Check c = checks.get(i);
			sb.append("    {\"name\": ").append(q(c.name))
					.append(", \"ok\": ").append(c.ok)
					.append(", \"detail\": ").append(q(c.detail)).append("}");
			sb.append(i + 1 < checks.size() ? ",\n" : "\n");
		}
		sb.append("  ],\n");
		sb.append("  \"errors\": [\n");
		for (int i = 0; i < errors.size(); i++) {
			sb.append("    ").append(q(errors.get(i)));
			sb.append(i + 1 < errors.size() ? ",\n" : "\n");
		}
		sb.append("  ]\n");
		sb.append("}\n");
		return sb.toString();
	}

	private static String sceneName() {
		Scene s = Game.scene();
		return s == null ? "null" : s.getClass().getSimpleName();
	}

	private static String q(String s) {
		if (s == null) {
			return "null";
		}
		StringBuilder sb = new StringBuilder("\"");
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
				case '"': sb.append("\\\""); break;
				case '\\': sb.append("\\\\"); break;
				case '\n': sb.append("\\n"); break;
				case '\r': sb.append("\\r"); break;
				case '\t': sb.append("\\t"); break;
				default:
					if (c < 0x20) {
						sb.append(String.format("\\u%04x", (int) c));
					} else {
						sb.append(c);
					}
			}
		}
		return sb.append('"').toString();
	}

	private static String stack(Throwable t) {
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		t.printStackTrace(pw);
		pw.flush();
		return sw.toString();
	}

	private static void log(String msg) {
		System.out.println("[aitest] " + msg);
	}
}
