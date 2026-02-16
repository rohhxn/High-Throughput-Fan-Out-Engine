package com.fanout.engine.cli;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fanout.engine.config.ConfigLoader;
import com.fanout.engine.core.EngineStatus;
import com.fanout.engine.core.FanOutEngine;
import com.fanout.engine.model.EngineConfig;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);
    private static FanOutEngine engine;

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printUsage();
            return;
        }
        String command = args[0];
        switch (command) {
            case "run" -> runCommand(args);
            case "status" -> statusCommand();
            case "stop" -> stopCommand();
            default -> printUsage();
        }
    }

    private static void runCommand(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: run <input.csv> <config.json>");
            return;
        }
        Path input = Path.of(args[1]);
        Path configPath = Path.of(args[2]);
        EngineConfig cfg = new ConfigLoader().load(configPath);
        EngineConfig merged = new EngineConfig(input, cfg.getSinks(), cfg.getMetricsIntervalSeconds(), cfg.getDlqPath(), cfg.getIngestionParallelism());
        engine = new FanOutEngine(merged);
        engine.start();
        Runtime.getRuntime().addShutdownHook(Thread.ofVirtual().start(() -> {
            if (engine != null) {
                engine.stop();
            }
        }));
    }

    private static void statusCommand() {
        if (engine == null) {
            System.out.println("Engine not started in this process");
            return;
        }
        EngineStatus status = engine.status();
        System.out.println("Status: " + status);
    }

    private static void stopCommand() {
        if (engine != null) {
            engine.stop();
        }
    }

    private static void printUsage() {
        System.out.println("Commands:");
        System.out.println("  run <input.csv> <config.json>");
        System.out.println("  status");
        System.out.println("  stop");
    }
}
