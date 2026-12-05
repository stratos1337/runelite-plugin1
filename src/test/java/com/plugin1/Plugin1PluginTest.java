package com.plugin1;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class Plugin1PluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(Plugin1Plugin.class);
		RuneLite.main(args);
	}
}
