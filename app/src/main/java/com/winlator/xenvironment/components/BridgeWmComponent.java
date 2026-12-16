package com.winlator.xenvironment.components;

import com.winlator.core.EnvVars;
import com.winlator.core.FileUtils;
import com.winlator.xenvironment.EnvironmentComponent;
import com.winlator.xenvironment.RootFS;

import java.io.File;
import java.util.Map;

/**
 * Runs Win4Wine's bridge-wm (a native aarch64 X11 window manager) in the
 * background on Winlator's X display before the guest program starts.
 *
 * It is started after XServerComponent (so the display socket exists) and
 * stopped when the environment stops, so no orphan process is left behind.
 */
public class BridgeWmComponent extends EnvironmentComponent {
    private Process process;
    private final Object lock = new Object();

    @Override
    public void start() {
        synchronized (lock) {
            if (process != null && process.isAlive()) return;

            RootFS rootFS = environment.getRootFS();
            File rootDir = rootFS.getRootDir();
            File wm = new File(rootDir, "usr/local/bin/bridge-wm");
            if (!wm.isFile()) return;

            File ipcDir = new File(rootDir, "tmp/win4wine-ipc");
            if (!ipcDir.isDirectory()) ipcDir.mkdirs();
            FileUtils.chmod(ipcDir, 0700);

            EnvVars envVars = new EnvVars();
            envVars.put("HOME", rootDir+RootFS.HOME_PATH);
            envVars.put("USER", RootFS.USER);
            envVars.put("TMPDIR", rootDir+"/tmp");
            envVars.put("DISPLAY", ":0");
            envVars.put("LD_LIBRARY_PATH", rootFS.getLibDir().getPath());
            envVars.put("PATH", rootDir+"/usr/local/bin:"+rootDir+"/usr/bin");

            try {
                ProcessBuilder processBuilder = new ProcessBuilder(
                        wm.getPath(), "--ipc", ipcDir.getPath(), "--no-composite");
                processBuilder.directory(rootDir);
                processBuilder.redirectErrorStream(true);
                processBuilder.redirectOutput(new File(rootDir, "tmp/bridge-wm.log"));
                Map<String, String> environment = processBuilder.environment();
                for (String name : envVars) environment.put(name, envVars.get(name));
                process = processBuilder.start();
            }
            catch (Exception e) {
                process = null;
            }
        }
    }

    @Override
    public void stop() {
        synchronized (lock) {
            if (process != null) {
                try {
                    process.destroy();
                    if (process.isAlive()) process.destroyForcibly();
                }
                catch (Exception ignored) {}
                process = null;
            }
        }
    }
}
