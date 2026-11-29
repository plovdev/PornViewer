package com.plovdev.pornviewer.pvvasupport.parser.lualibs;

import org.jspecify.annotations.NonNull;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.JseBaseLib;

import java.io.InputStream;

public class SafeJseBaseLib extends JseBaseLib {
    public SafeJseBaseLib() {

    }

    @Override
    public LuaValue call(@NonNull LuaValue modname, @NonNull LuaValue env) {
        LuaValue res = super.call(modname, env);
        env.set("dofile", LuaValue.NIL);
        env.set("loadfile", LuaValue.NIL);
        env.set("load", LuaValue.NIL);

        return res;
    }

    @Override
    public InputStream findResource(String s) {
        return null;
    }
}