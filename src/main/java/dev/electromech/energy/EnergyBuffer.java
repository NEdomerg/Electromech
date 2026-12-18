package dev.electromech.energy;

import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Простой буфер энергии (единица — «Э»). */
public final class EnergyBuffer {
	public enum Mode {
		/** Генератор: отдаёт энергию, сам ничего не принимает. */
		SOURCE,
		/** Кабель: принимает и отдаёт, выравнивает заряд с соседями. */
		CONDUCTOR,
		/** Потребитель: только принимает. */
		SINK
	}

	public final Mode mode;
	public final int capacity;
	public final int maxTransfer;
	private int energy;

	public EnergyBuffer(Mode mode, int capacity, int maxTransfer) {
		this.mode = mode;
		this.capacity = capacity;
		this.maxTransfer = maxTransfer;
	}

	public int getEnergy() {
		return energy;
	}

	public int space() {
		return capacity - energy;
	}

	public float fill() {
		return capacity == 0 ? 0f : (float) energy / capacity;
	}

	/** Возвращает, сколько реально принято. */
	public int insert(int amount) {
		int accepted = Math.max(0, Math.min(amount, space()));
		energy += accepted;
		return accepted;
	}

	/** Возвращает, сколько реально извлечено. */
	public int extract(int amount) {
		int taken = Math.max(0, Math.min(amount, energy));
		energy -= taken;
		return taken;
	}

	public void save(ValueOutput output) {
		output.putInt("energy", energy);
	}

	public void load(ValueInput input) {
		energy = Mth.clamp(input.getIntOr("energy", 0), 0, capacity);
	}
}
