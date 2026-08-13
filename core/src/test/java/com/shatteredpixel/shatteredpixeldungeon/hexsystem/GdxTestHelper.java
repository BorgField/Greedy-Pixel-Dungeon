package com.shatteredpixel.shatteredpixeldungeon.hexsystem;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Clipboard;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试用 Gdx 桩：初始化 Gdx.app 等静态字段，
 * 使不依赖渲染的逻辑（海克斯数据加载、GLog）可在无渲染环境下运行。
 */
public class GdxTestHelper {

	private static boolean initialized;

	public static void init() {
		if (initialized) {
			return;
		}
		Gdx.app = new Application() {
			@Override
			public ApplicationListener getApplicationListener() {
				return null;
			}

			@Override
			public Graphics getGraphics() {
				return null;
			}

			@Override
			public Audio getAudio() {
				return null;
			}

			@Override
			public Input getInput() {
				return null;
			}

			@Override
			public Files getFiles() {
				return null;
			}

			@Override
			public Net getNet() {
				return null;
			}

			@Override
			public void log(String tag, String message) {
			}

			@Override
			public void log(String tag, String message, Throwable exception) {
			}

			@Override
			public void error(String tag, String message) {
			}

			@Override
			public void error(String tag, String message, Throwable exception) {
			}

			@Override
			public void debug(String tag, String message) {
			}

			@Override
			public void debug(String tag, String message, Throwable exception) {
			}

			@Override
			public void setLogLevel(int logLevel) {
			}

			@Override
			public int getLogLevel() {
				return LOG_NONE;
			}

			@Override
			public void setApplicationLogger(ApplicationLogger applicationLogger) {
			}

			@Override
			public ApplicationLogger getApplicationLogger() {
				return null;
			}

			@Override
			public Application.ApplicationType getType() {
				return Application.ApplicationType.HeadlessDesktop;
			}
			@Override
			public int getVersion() {
				return 0;
			}

			@Override
			public long getJavaHeap() {
				return 0;
			}

			@Override
			public long getNativeHeap() {
				return 0;
			}

			@Override
			public Preferences getPreferences(String name) {
				return new Preferences() {
					private final Map<String, Object> values = new HashMap<>();

					@Override
					public Preferences putBoolean(String key, boolean val) {
						values.put(key, val);
						return this;
					}

					@Override
					public Preferences putInteger(String key, int val) {
						values.put(key, val);
						return this;
					}

					@Override
					public Preferences putLong(String key, long val) {
						values.put(key, val);
						return this;
					}

					@Override
					public Preferences putFloat(String key, float val) {
						values.put(key, val);
						return this;
					}

					@Override
					public Preferences putString(String key, String val) {
						values.put(key, val);
						return this;
					}

					@Override
					public Preferences put(Map<String, ?> vals) {
						values.putAll(vals);
						return this;
					}

					@Override
					public boolean getBoolean(String key) {
						return values.containsKey(key) && (Boolean) values.get(key);
					}

					@Override
					public int getInteger(String key) {
						return values.containsKey(key) ? (Integer) values.get(key) : 0;
					}

					@Override
					public long getLong(String key) {
						return values.containsKey(key) ? (Long) values.get(key) : 0L;
					}

					@Override
					public float getFloat(String key) {
						return values.containsKey(key) ? (Float) values.get(key) : 0f;
					}

					@Override
					public String getString(String key) {
						return values.containsKey(key) ? (String) values.get(key) : "";
					}

					@Override
					public boolean getBoolean(String key, boolean defValue) {
						return values.containsKey(key) ? (Boolean) values.get(key) : defValue;
					}

					@Override
					public int getInteger(String key, int defValue) {
						return values.containsKey(key) ? (Integer) values.get(key) : defValue;
					}

					@Override
					public long getLong(String key, long defValue) {
						return values.containsKey(key) ? (Long) values.get(key) : defValue;
					}

					@Override
					public float getFloat(String key, float defValue) {
						return values.containsKey(key) ? (Float) values.get(key) : defValue;
					}

					@Override
					public String getString(String key, String defValue) {
						return values.containsKey(key) ? (String) values.get(key) : defValue;
					}

					@Override
					public Map<String, ?> get() {
						return values;
					}

					@Override
					public boolean contains(String key) {
						return values.containsKey(key);
					}

					@Override
					public void clear() {
						values.clear();
					}

					@Override
					public void remove(String key) {
						values.remove(key);
					}

					@Override
					public void flush() {
					}
				};
			}

			@Override
			public Clipboard getClipboard() {
				return null;
			}

			@Override
			public void postRunnable(Runnable runnable) {
			}

			@Override
			public void exit() {
			}

			@Override
			public void addLifecycleListener(LifecycleListener listener) {
			}

			@Override
			public void removeLifecycleListener(LifecycleListener listener) {
			}
		};
		initialized = true;
	}
}