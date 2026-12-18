package dev.electromech.kinetic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Кэшированная кинетическая сеть. Обход графа (BFS) выполняется только когда изменилась
 * конструкция (глобальный счётчик версии); в остальное время «главный» источник
 * просто суммирует числа по готовому списку узлов — без аллокаций и поиска блоков.
 */
public final class KineticNetwork {
	public static final int MAX_NODES = 512;

	private static final Direction[] DIRECTIONS = Direction.values();
	private static final AtomicInteger VERSION = new AtomicInteger();

	private final int version;
	private final List<KineticBlockEntity> nodes;
	private final List<KineticBlockEntity> sources;
	private final long leader;

	private KineticNetwork(int version, List<KineticBlockEntity> nodes, List<KineticBlockEntity> sources, long leader) {
		this.version = version;
		this.nodes = nodes;
		this.sources = sources;
		this.leader = leader;
	}

	/** Сообщить, что конструкция сетей изменилась. */
	public static void invalidate() {
		VERSION.incrementAndGet();
	}

	/** Вызывается каждым источником из work(); считает только главный источник сети. */
	public static void solve(Level level, KineticBlockEntity self) {
		int current = VERSION.get();
		KineticNetwork net = self.network();
		if (net == null || net.version != current) {
			net = build(level, self, current);
		}
		if (net.leader != self.getBlockPos().asLong()) {
			return;
		}
		net.apply(level);
	}

	private static KineticNetwork build(Level level, KineticBlockEntity start, int version) {
		List<KineticBlockEntity> nodes = new ArrayList<>();
		List<KineticBlockEntity> sources = new ArrayList<>();
		Set<Long> seen = new HashSet<>();
		ArrayDeque<KineticBlockEntity> queue = new ArrayDeque<>();
		seen.add(start.getBlockPos().asLong());
		queue.add(start);

		long leader = Long.MAX_VALUE;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		while (!queue.isEmpty() && nodes.size() < MAX_NODES) {
			KineticBlockEntity current = queue.poll();
			nodes.add(current);
			if (current.isSourceType()) {
				sources.add(current);
				leader = Math.min(leader, current.getBlockPos().asLong());
			}

			for (Direction dir : DIRECTIONS) {
				if (!current.connectsTo(dir)) {
					continue;
				}
				cursor.setWithOffset(current.getBlockPos(), dir);
				if (level.getBlockEntity(cursor) instanceof KineticBlockEntity neighbour
						&& neighbour.connectsTo(dir.getOpposite())
						&& seen.add(cursor.asLong())) {
					queue.add(neighbour);
				}
			}
		}

		KineticNetwork net = new KineticNetwork(version, nodes, sources, leader);
		for (KineticBlockEntity node : nodes) {
			node.setNetwork(net); // остальные источники сети перестраивать уже не придётся
		}
		return net;
	}

	private void apply(Level level) {
		int load = 0;
		for (KineticBlockEntity node : nodes) {
			if (node.isRemoved()) {
				invalidate(); // подстраховка: пересоберём на следующем проходе
				return;
			}
			load += node.stressImpact();
		}

		int capacity = 0;
		int active = 0;
		float speed = Float.MAX_VALUE;
		for (KineticBlockEntity source : sources) {
			int cap = source.stressCapacity();
			if (cap > 0) {
				capacity += cap;
				active++;
				speed = Math.min(speed, source.sourceSpeed());
			}
		}

		int share = active > 0 ? load / active : 0;
		for (KineticBlockEntity source : sources) {
			source.onSolved(share);
		}

		// Перегруз (нагрузка > мощность) или нет источников: сеть стоит.
		if (active > 0 && capacity >= load) {
			long now = level.getGameTime();
			for (KineticBlockEntity node : nodes) {
				node.drive(speed, now);
			}
		}
	}
}
