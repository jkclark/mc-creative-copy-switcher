package com.jkclark.creativecopy;

import net.minecraft.world.level.Level;

/** Lets a chunk section say where it is, so changes made to the section directly (by edit mods) can be tracked. */
public interface SectionOwner {
	void creativecopy$setOwner(Level level, int chunkX, int sectionY, int chunkZ);
}
