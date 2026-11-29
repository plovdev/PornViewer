package com.plovdev.pornviewer.pvvasupport.parser;

import com.google.gson.reflect.TypeToken;
import com.plovdev.pornviewer.core.models.porn.CategoryInfo;
import com.plovdev.pornviewer.core.models.porn.FullVideoInfo;
import com.plovdev.pornviewer.core.models.porn.ModelInfo;
import com.plovdev.pornviewer.core.models.porn.ShortVideoInfo;
import com.plovdev.pornviewer.pvvasupport.exceptions.ScriptExecutionException;
import com.plovdev.pornviewer.pvvasupport.parser.lualibs.*;
import com.plovdev.pornviewer.services.json.JSONSerializer;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LoadState;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.compiler.LuaC;
import org.luaj.vm2.lib.StringLib;
import org.luaj.vm2.lib.TableLib;
import org.plovdev.pvva.models.PVVAHost;
import org.plovdev.pvva.models.parsers.MainParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class ScriptEngineExecutor {
    private static final Logger log = LoggerFactory.getLogger(ScriptEngineExecutor.class);
    private final Globals globals = new Globals();

    public ScriptEngineExecutor(@NonNull PVVAHost host) {
        LuaTable pkg = new LuaTable();
        pkg.set("loaded", new LuaTable());
        globals.set("package", pkg);

        globals.load(new SafeJseBaseLib());
        globals.load(new StringLib());
        globals.load(new TableLib());
        globals.load(new HtmlLib());
        globals.load(new JsonLib());
        globals.load(new HashLib());
        globals.load(new PornViewerLib(host));

        LoadState.install(globals);
        LuaC.install(globals);

        MainParser parser = host.mainParser();
        String scriptCode = parser.rawScript();
        LuaValue chunk = globals.load(scriptCode, "script");
        if (chunk.isnil() || !chunk.isfunction()) {
            throw new RuntimeException("Failed to load Lua script");
        }
        chunk.call();
    }

    private <V> V executeAndDeserialize(MethodName methodName, String input, TypeToken<V> type) {
        try {
            String parsedJson = execute(methodName.getMethodName(), input);
            if (parsedJson != null) {
                return JSONSerializer.deserialize(parsedJson, type.getType());
            } else {
                throw new IllegalArgumentException("Parsed JSON can't be null");
            }
        } catch (Exception e) {
            throw new ScriptExecutionException(e);
        }
    }

    /**
     * Invoke lua method from loaded script in safe sandbox.
     *
     * @param method    method name (function name in Lua script)
     * @param inputData input page (HTML, JSON, XML, raw string) to parsing
     * @return serialized JSON of required object dto.
     */
    public synchronized @Nullable String execute(String method, String inputData) throws NoSuchMethodException {
        LuaValue func = globals.get(method);
        if (func.isnil()) {
            throw new NoSuchMethodException("Function '" + method + "' not found in Lua script");
        }

        LuaValue result = func.call(LuaValue.valueOf(inputData));
        if (result.isstring()) {
            return result.tojstring();
        } else if (result.isnil()) {
            return null;
        } else {
            return result.toString();
        }
    }


    //===========PUBLIC API===========\\

    public List<CategoryInfo> parseCategories(String rawInput) {
        return executeAndDeserialize(MethodName.CATEGORIES, rawInput, new TypeToken<>() {
        });
    }

    public FullVideoInfo parseFullVideoInfo(String rawInput) {
        return executeAndDeserialize(MethodName.FULL_VIDEO_INFO, rawInput, new TypeToken<>() {
        });
    }

    public List<ModelInfo> parseModels(String rawInput) {
        return executeAndDeserialize(MethodName.MODELS, rawInput, new TypeToken<>() {
        });
    }

    public List<ShortVideoInfo> parseVideos(String rawInput) {
        return executeAndDeserialize(MethodName.VIDEOS, rawInput, new TypeToken<>() {
        });
    }
}