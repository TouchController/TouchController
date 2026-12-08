package top.fifthlight.touchcontroller.common.config.preset.info.serialization

import com.ubertob.kondor.json.JBoolean
import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions
import top.fifthlight.touchcontroller.common.config.preset.info.PresetControlInfo

object JPresetControlInfo : JObj<PresetControlInfo>() {
    private val splitControls by JFieldMaybe(PresetControlInfo::splitControls, JBoolean)
    private val disableTouchGesture by JFieldMaybe(PresetControlInfo::disableTouchGesture, JBoolean)
    private val disableCrosshair by JFieldMaybe(PresetControlInfo::disableCrosshair, JBoolean)
    private val customConditions by JFieldMaybe(PresetControlInfo::customConditions, JLayerCustomConditions)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = PresetControlInfo(
        splitControls = (+splitControls) ?: false,
        disableTouchGesture = (+disableTouchGesture) ?: false,
        disableCrosshair = (+disableCrosshair) ?: true,
        customConditions = (+customConditions) ?: LayerCustomConditions(),
    )
}
