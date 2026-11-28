package com.frontiermilitary.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Полевая раскладушка: настоящая кровать на 2 блока (спать, сброс времени, точка возрождения) без блок-сущности и анимированной модели. */
public class FieldCotBlock extends BedBlock {
    public FieldCotBlock(Properties properties) {
        super(DyeColor.GREEN, properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    @SuppressWarnings("deprecation")
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
