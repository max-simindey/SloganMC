package ru.themixray.mainplugin.util;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.message.Message;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public class ErrorHandler {
    public ErrorHandler() {
        registerLoggerFilters(new AbstractFilter() {
            private static final boolean USE_RAW_STRING = false;

            @NotNull
            private boolean doBlock(Level level, String message, Throwable error) {
                if (level == Level.ERROR && error != null) {
                   String msg = error.getMessage();
                   if (msg == null) return false;
                   return msg.endsWith("/data/raids.dat (No such file or directory)") ||
                    msg.endsWith("Cannot invoke \"io.github.kosmx.emotes.server.network.IServerNetworkInstance.getEmoteTracker()\" because the " +
                    "return value of \"io.github.kosmx.emotes.server.network.AbstractServerEmotePlay.getPlayerNetworkInstance(Object)\" is null");
                }
                return false;
            }

            @Override
            public Result filter(LogEvent event) {
                Message msg = event == null ? null : event.getMessage();
                String message = msg == null ? null : (USE_RAW_STRING
                        ? msg.getFormat()
                        : msg.getFormattedMessage());
                return doBlock(event.getLevel(),message,event.getThrown()) ? onMismatch : onMatch;
            }

            @Override
            public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
                return doBlock(level,(msg == null ? null : msg.toString()),t) ? onMismatch : onMatch;
            }

            @Override
            public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
                return doBlock(level,msg,(params.length == 1 && params[0] instanceof Throwable) ? (Throwable) params[0] : null) ? onMismatch : onMatch;
            }

            @Override
            public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
                String message = msg == null ? null : (USE_RAW_STRING
                        ? msg.getFormat()
                        : msg.getFormattedMessage());
                return doBlock(level,message,t) ? onMismatch : onMatch;
            }
        });
    }

    private void registerLoggerFilters(Filter... filters) {
        org.apache.logging.log4j.Logger rootLogger = LogManager.getRootLogger();
        if (!(rootLogger instanceof Logger)) return;

        Logger logger = (Logger) rootLogger;
        for (Filter filter : filters)
            logger.addFilter(filter);
    }
}
