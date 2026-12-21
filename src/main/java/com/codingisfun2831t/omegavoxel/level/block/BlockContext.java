package com.codingisfun2831t.omegavoxel.level.block;

import com.codingisfun2831t.omegavoxel.level.Level;

import java.util.Random;

public record BlockContext(Random random, Level level, Block block, int x, int y, int z) {
}
