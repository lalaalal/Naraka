package com.yummy.naraka.client.util;

import com.yummy.naraka.Platform;

public class SodiumCompat {
    public static final boolean LOADED = Platform.getInstance().modExists("sodium");
}
