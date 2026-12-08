package top.fifthlight.touchcontroller.common.config.preset.info.serialization

import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.JString
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.config.preset.info.CustomCondition

object JCustomCondition : JObj<CustomCondition>() {
    private val name by JFieldMaybe(CustomCondition::name, JString)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = CustomCondition(
        name = +name,
    )
}
