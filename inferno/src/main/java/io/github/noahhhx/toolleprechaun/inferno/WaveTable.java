/*
 * Copyright (c) 2019, Kyleeld <https://github.com/kyleeld>
 * Copyright (c) 2019, RuneLitePlus <https://runelitepl.us>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package io.github.noahhhx.toolleprechaun.inferno;

import java.util.Map;

/** The monsters of each Inferno wave, as combat levels. */
final class WaveTable
{
	/** Zuk is alone on the last wave. */
	static final int LAST_WAVE = 69;

	private static final int NIBBLER = 32;
	private static final int BAT = 85;
	private static final int BLOB = 165;
	private static final int MELEE = 240;
	private static final int RANGER = 370;
	private static final int MAGE = 490;
	private static final int JAD = 900;
	private static final int ZUK = 1400;

	private static final Map<Integer, String> SIMPLE_NAMES = Map.of(
		NIBBLER, "Nibbler",
		BAT, "Bat",
		BLOB, "Blob",
		MELEE, "Meleer",
		RANGER, "Ranger",
		MAGE, "Mage",
		JAD, "Jad",
		ZUK, "Zuk");

	private static final Map<Integer, String> COMPLEX_NAMES = Map.of(
		NIBBLER, "Jal-Nib",
		BAT, "Jal-MejRah",
		BLOB, "Jal-Ak",
		MELEE, "Jal-ImKot",
		RANGER, "Jal-Xil",
		MAGE, "Jal-Zek",
		JAD, "JalTok-Jad",
		ZUK, "TzKal-Zuk");

	/** Index is the wave number minus one. */
	private static final int[][] WAVES = {
		{32, 32, 32, 85}, // 1
		{32, 32, 32, 85, 85}, // 2
		{32, 32, 32, 32, 32, 32}, // 3
		{32, 32, 32, 165}, // 4
		{32, 32, 32, 85, 165}, // 5
		{32, 32, 32, 85, 85, 165}, // 6
		{32, 32, 32, 165, 165}, // 7
		{32, 32, 32, 32, 32, 32}, // 8
		{32, 32, 32, 240}, // 9
		{32, 32, 32, 85, 240}, // 10
		{32, 32, 32, 85, 85, 240}, // 11
		{32, 32, 32, 165, 240}, // 12
		{32, 32, 32, 85, 165, 240}, // 13
		{32, 32, 32, 85, 85, 165, 240}, // 14
		{32, 32, 32, 165, 165, 240}, // 15
		{32, 32, 32, 240, 240}, // 16
		{32, 32, 32, 32, 32, 32}, // 17
		{32, 32, 32, 370}, // 18
		{32, 32, 32, 85, 370}, // 19
		{32, 32, 32, 85, 85, 370}, // 20
		{32, 32, 32, 165, 370}, // 21
		{32, 32, 32, 85, 165, 370}, // 22
		{32, 32, 32, 85, 85, 165, 370}, // 23
		{32, 32, 32, 165, 165, 370}, // 24
		{32, 32, 32, 240, 370}, // 25
		{32, 32, 32, 85, 240, 370}, // 26
		{32, 32, 32, 85, 85, 240, 370}, // 27
		{32, 32, 32, 165, 240, 370}, // 28
		{32, 32, 32, 85, 165, 240, 370}, // 29
		{32, 32, 32, 85, 85, 165, 240, 370}, // 30
		{32, 32, 32, 165, 165, 240, 370}, // 31
		{32, 32, 32, 240, 240, 370}, // 32
		{32, 32, 32, 370, 370}, // 33
		{32, 32, 32, 32, 32, 32}, // 34
		{32, 32, 32, 490}, // 35
		{32, 32, 32, 85, 490}, // 36
		{32, 32, 32, 85, 85, 490}, // 37
		{32, 32, 32, 165, 490}, // 38
		{32, 32, 32, 85, 165, 490}, // 39
		{32, 32, 32, 85, 85, 165, 490}, // 40
		{32, 32, 32, 165, 165, 490}, // 41
		{32, 32, 32, 240, 490}, // 42
		{32, 32, 32, 85, 240, 490}, // 43
		{32, 32, 32, 85, 85, 240, 490}, // 44
		{32, 32, 32, 165, 240, 490}, // 45
		{32, 32, 32, 85, 165, 240, 490}, // 46
		{32, 32, 32, 85, 85, 165, 240, 490}, // 47
		{32, 32, 32, 165, 165, 240, 490}, // 48
		{32, 32, 32, 240, 240, 490}, // 49
		{32, 32, 32, 370, 490}, // 50
		{32, 32, 32, 85, 370, 490}, // 51
		{32, 32, 32, 85, 85, 370, 490}, // 52
		{32, 32, 32, 165, 370, 490}, // 53
		{32, 32, 32, 85, 165, 370, 490}, // 54
		{32, 32, 32, 85, 85, 165, 370, 490}, // 55
		{32, 32, 32, 165, 165, 370, 490}, // 56
		{32, 32, 32, 240, 370, 490}, // 57
		{32, 32, 32, 85, 240, 370, 490}, // 58
		{32, 32, 32, 85, 85, 240, 370, 490}, // 59
		{32, 32, 32, 165, 240, 370, 490}, // 60
		{32, 32, 32, 85, 165, 240, 370, 490}, // 61
		{32, 32, 32, 85, 85, 165, 240, 370, 490}, // 62
		{32, 32, 32, 165, 165, 240, 370, 490}, // 63
		{32, 32, 32, 240, 240, 370, 490}, // 64
		{32, 32, 32, 370, 370, 490}, // 65
		{32, 32, 32, 490, 490}, // 66
		{900}, // 67
		{900, 900, 900}, // 68
		{1400}, // 69
	};

	private WaveTable()
	{
	}

	/** The combat levels of the monsters on a wave, or {@code null} if there is no such wave. */
	static int[] monsters(int wave)
	{
		return wave >= 1 && wave <= WAVES.length ? WAVES[wave - 1] : null;
	}

	static String name(int level, boolean complex)
	{
		return (complex ? COMPLEX_NAMES : SIMPLE_NAMES).get(level);
	}
}
