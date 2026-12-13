package com.simibubi.create.content.kinetics.belt;

import static net.minecraft.world.level.block.Block.box;

import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.AllShapes;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BeltShapes {

	private static final VoxelShape SLOPE_DESC_PART = makeSlopePart(false), SLOPE_ASC_PART = makeSlopePart(true), SIDEWAYS_FULL_PART = makeSidewaysFull(), SIDEWAYS_END_PART = makeSidewaysEnding(), FLAT_FULL_PART = makeFlatFull(), FLAT_END_PART = makeFlatEnding();

	private static final VoxelShape SOUTH_MASK = box(0, -5, 8, 16, 16 + 5, 16);
	private static final VoxelShape NORTH_MASK = box(0, -5, 0, 16, 16 + 5, 8);

	private static final VoxelShaper VERTICAL_FULL = VerticalBeltShaper.make(FLAT_FULL_PART), VERTICAL_END = VerticalBeltShaper.make(
		compose(FLAT_END_PART, FLAT_FULL_PART)), VERTICAL_START = VerticalBeltShaper.make(compose(
		FLAT_FULL_PART,
		FLAT_END_PART
	));

	private static final VoxelShaper FLAT_FULL = VoxelShaper.forHorizontalAxis(
		FLAT_FULL_PART,
		Axis.Z
	), FLAT_END = VoxelShaper.forHorizontal(
		compose(FLAT_END_PART, FLAT_FULL_PART),
		Direction.SOUTH
	), FLAT_START = VoxelShaper.forHorizontal(compose(FLAT_FULL_PART, FLAT_END_PART), Direction.SOUTH);

	private static final VoxelShaper SIDE_FULL = VoxelShaper.forHorizontalAxis(
		SIDEWAYS_FULL_PART,
		Axis.Z
	), SIDE_END = VoxelShaper.forHorizontal(
		compose(SIDEWAYS_END_PART, SIDEWAYS_FULL_PART),
		Direction.SOUTH
	), SIDE_START = VoxelShaper.forHorizontal(compose(SIDEWAYS_FULL_PART, SIDEWAYS_END_PART), Direction.SOUTH);

	private static final VoxelShaper SLOPE_DESC = VoxelShaper.forHorizontal(
		SLOPE_DESC_PART,
		Direction.SOUTH
	), SLOPE_ASC = VoxelShaper.forHorizontal(
		SLOPE_ASC_PART,
		Direction.SOUTH
	), SLOPE_DESC_END = VoxelShaper.forHorizontal(
		compose(FLAT_END_PART, SLOPE_DESC_PART),
		Direction.SOUTH
	), SLOPE_DESC_START = VoxelShaper.forHorizontal(
		compose(SLOPE_DESC_PART, FLAT_END_PART),
		Direction.SOUTH
	), SLOPE_ASC_END = VoxelShaper.forHorizontal(
		compose(FLAT_END_PART, SLOPE_ASC_PART),
		Direction.SOUTH
	), SLOPE_ASC_START = VoxelShaper.forHorizontal(
		compose(
			SLOPE_ASC_PART,
			FLAT_END_PART
		), Direction.SOUTH
	);

	private static final VoxelShaper PARTIAL_CASING = VoxelShaper.forHorizontal(
		box(0, 0, 5, 16, 11, 16),
		Direction.SOUTH
	);

	private static final VoxelShape HORIZONTAL_MIDDLE_CASING = box(0, 0, 0, 16, 11, 16);
	private static final VoxelShaper HORIZONTAL_CASING = VoxelShaper.forAxis(
		Shapes.join(
			box(0, 0, 5, 16, 16, 16),
			box(0, 4, 5, 16, 12, 11),
			BooleanOp.ONLY_FIRST
		), Axis.Y
	);
	private static final VoxelShaper VERTICAL_MIDDLE_CASING = VoxelShaper.forAxis(box(5, 0, 0, 11, 16, 16), Axis.Y);
	private static final VoxelShaper VERTICAL_CASING = VoxelShaper.forAxis(
		Shapes.or(
			box(2, 2, 0, 14, 14, 2),
			box(2, 2, 14, 14, 14, 16),
			VERTICAL_MIDDLE_CASING.get(Direction.UP)
		),
		Axis.Y
	);
	private static final VoxelShape VERTICAL_MIDDLE_Z_CASING = box(0, 0, 5, 16, 16, 11);
	private static final VoxelShape VERTICAL_Z_CASING = Shapes.or(
		box(0, 2, 2, 2, 14, 14),
		box(14, 2, 2, 16, 14, 14),
		VERTICAL_MIDDLE_Z_CASING
	);

	static Map<BlockState, VoxelShape> cache = new HashMap<>();
	static Map<BlockState, VoxelShape> occlusionCache = new HashMap<>();
	static Map<BlockState, VoxelShape> collisionCache = new HashMap<>();

	private static VoxelShape compose(VoxelShape southPart, VoxelShape northPart) {
		return Shapes.or(
			Shapes.joinUnoptimized(SOUTH_MASK, southPart, BooleanOp.AND),
			Shapes.joinUnoptimized(NORTH_MASK, northPart, BooleanOp.AND)
		);
	}

	private static VoxelShape makeSlopePart(boolean ascendingInstead) {
		VoxelShape slice = box(1, 0, 15, 15, 11, 16);
		VoxelShape result = Shapes.empty();

		for (int i = 0; i < 16; i++) {

			int yOffset = ascendingInstead ? 10 - i : i - 5;

			result = Shapes.or(
				result,
				slice.move(0, yOffset / 16.0f, -i / 16.0f)
			);
		}

		return result;
	}

	private static VoxelShape makeFlatEnding() {
		return Shapes.or(box(1, 4, 0, 15, 12, 16), box(1, 3, 1, 15, 13, 15));
	}

	private static VoxelShape makeFlatFull() {
		return box(1, 3, 0, 15, 13, 16);
	}

	private static VoxelShape makeSidewaysEnding() {
		return Shapes.or(box(4, 1, 0, 12, 15, 16), box(3, 1, 1, 13, 15, 15));
	}

	private static VoxelShape makeSidewaysFull() {
		return box(3, 1, 0, 13, 15, 16);
	}

	public static VoxelShape getShape(BlockState state) {
		if (cache.containsKey(state)) {
			return cache.get(state);
		}
		VoxelShape createdShape = Shapes.or(getBeltShape(state), getCasingShape(state));
		cache.put(state, createdShape);
		return createdShape;
	}

	public static VoxelShape getOcclusionShape(BlockState state) {
		if (occlusionCache.containsKey(state)) {
			return occlusionCache.get(state);
		}
		VoxelShape createdShape;
		if (state.getValue(BeltBlock.CASING)) {
			BeltSlope slope = state.getValue(BeltBlock.SLOPE);
			if (slope == BeltSlope.VERTICAL) {
				VoxelShape casing;
				boolean middle = state.getValue(BeltBlock.PART) == BeltPart.MIDDLE;
				if (state.getValue(BeltBlock.HORIZONTAL_FACING).getAxis() == Axis.Z) {
					casing = middle ? VERTICAL_MIDDLE_Z_CASING : VERTICAL_Z_CASING;
				} else {
					casing = (middle ? VERTICAL_MIDDLE_CASING : VERTICAL_CASING).get(Direction.UP);
				}
				createdShape = Shapes.or(getBeltShape(state), casing);
			} else if (slope == BeltSlope.SIDEWAYS) {
				boolean middle = state.getValue(BeltBlock.PART) == BeltPart.MIDDLE;
				Direction direction = state.getValue(BeltBlock.HORIZONTAL_FACING).getAxis().getPositive();
				VoxelShape casing = (middle ? VERTICAL_MIDDLE_CASING : VERTICAL_CASING).get(direction);
				createdShape = Shapes.or(getBeltShape(state), casing);
			} else if (slope == BeltSlope.HORIZONTAL) {
				if (state.getValue(BeltBlock.PART) == BeltPart.MIDDLE) {
					createdShape = Shapes.or(getBeltShape(state), HORIZONTAL_MIDDLE_CASING);
				} else {
					Direction direction = state.getValue(BeltBlock.HORIZONTAL_FACING).getAxis().getPositive();
					createdShape = Shapes.or(getBeltShape(state), HORIZONTAL_CASING.get(direction));
				}
			} else {
				createdShape = getShape(state);
			}
		} else {
			createdShape = getShape(state);
		}
		occlusionCache.put(state, createdShape);
		return createdShape;
	}

	public static VoxelShape getCollisionShape(BlockState state) {
		if (collisionCache.containsKey(state)) {
			return collisionCache.get(state);
		}
		VoxelShape createdShape = Shapes.joinUnoptimized(AllShapes.BELT_COLLISION_MASK, getShape(state), BooleanOp.AND);
		collisionCache.put(state, createdShape);
		return createdShape;
	}

	private static VoxelShape getBeltShape(BlockState state) {
		Direction facing = state.getValue(BeltBlock.HORIZONTAL_FACING);
		Axis axis = facing.getAxis();
		BeltPart part = state.getValue(BeltBlock.PART);
		BeltSlope slope = state.getValue(BeltBlock.SLOPE);

		if (slope == BeltSlope.VERTICAL) {
			if (part == BeltPart.MIDDLE || part == BeltPart.PULLEY) {
				return VERTICAL_FULL.get(axis);
			}
			return (part == BeltPart.START ? VERTICAL_START : VERTICAL_END).get(facing);
		}

		if (slope == BeltSlope.HORIZONTAL) {
			if (part == BeltPart.MIDDLE || part == BeltPart.PULLEY) {
				return FLAT_FULL.get(axis);
			}
			return (part == BeltPart.START ? FLAT_START : FLAT_END).get(facing);
		}

		if (slope == BeltSlope.SIDEWAYS) {
			if (part == BeltPart.MIDDLE || part == BeltPart.PULLEY) {
				return SIDE_FULL.get(axis);
			}
			return (part == BeltPart.START ? SIDE_START : SIDE_END).get(facing);
		}

		if (part == BeltPart.MIDDLE || part == BeltPart.PULLEY) {
			return (slope == BeltSlope.DOWNWARD ? SLOPE_DESC : SLOPE_ASC).get(facing);
		}
		if (part == BeltPart.START) {
			return (slope == BeltSlope.DOWNWARD ? SLOPE_DESC_START : SLOPE_ASC_START).get(facing);
		}
		if (part == BeltPart.END) {
			return (slope == BeltSlope.DOWNWARD ? SLOPE_DESC_END : SLOPE_ASC_END).get(facing);
		}

		return Shapes.empty();
	}

	private static VoxelShape getCasingShape(BlockState state) {
		if (!state.getValue(BeltBlock.CASING)) {
			return Shapes.empty();
		}

		Direction facing = state.getValue(BeltBlock.HORIZONTAL_FACING);
		BeltPart part = state.getValue(BeltBlock.PART);
		BeltSlope slope = state.getValue(BeltBlock.SLOPE);

		if (slope == BeltSlope.VERTICAL) {
			return Shapes.empty();
		}
		if (slope == BeltSlope.SIDEWAYS) {
			return Shapes.empty();
		}

		if (slope == BeltSlope.HORIZONTAL) {
			return AllShapes.CASING_11PX.get(Direction.UP);
		}

		if (part == BeltPart.MIDDLE || part == BeltPart.PULLEY) {
			return PARTIAL_CASING.get(slope == BeltSlope.UPWARD ? facing : facing.getOpposite());
		}

		if (part == BeltPart.START) {
			return slope == BeltSlope.UPWARD ? AllShapes.CASING_11PX.get(Direction.UP) :
				PARTIAL_CASING.get(facing.getOpposite());
		}
		if (part == BeltPart.END) {
			return slope == BeltSlope.DOWNWARD ? AllShapes.CASING_11PX.get(Direction.UP) : PARTIAL_CASING.get(facing);
		}

		return Shapes.block();
	}

	private static class VerticalBeltShaper extends VoxelShaper {

		public static VoxelShaper make(VoxelShape southBeltShape) {
			return forDirectionsWithRotation(
				rotatedCopy(southBeltShape, new Vec3(-90, 0, 0)),
				Direction.SOUTH,
				Direction.Plane.HORIZONTAL,
				direction -> new Vec3(
					direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 0 : 180,
					-direction.toYRot(),
					0
				)
			);
		}
	}

}
