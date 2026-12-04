package com.george_vi.electroenergetics.foundation.scroll_value;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;

/** Простое целочисленное серверное поведение: диапазон и начальное значение (ValueSettings по умолчанию: строка 0, значение). */
public class IntServerScrollValueBehaviour extends ServerScrollValueBehaviour {
    public IntServerScrollValueBehaviour(SmartBlockEntity be, int min, int max, int initial) {
        super(be);
        this.between(min, max);
        this.value = initial;
    }
}
