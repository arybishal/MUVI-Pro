package com.muvipattern.studio.core.sqlstate

import com.muvipattern.studio.core.sync.Interpretation
import com.muvipattern.studio.core.sync.Op
import com.muvipattern.studio.core.sync.OpDecode
import com.muvipattern.studio.core.sync.OpTextReader
import com.muvipattern.studio.core.sync.decodeOp
import com.muvipattern.studio.core.sync.judgeOp
import com.muvipattern.studio.core.sync.sha256Hex
import com.muvipattern.studio.core.sync.utf8LengthOrMinusOne

/** What admission needs to know about one op line, judged with no state (see [judgeLine]). */
sealed class Judged {
    /** The line cannot be read as an op; [problem] is the decode problem's name. */
    class Malformed(val problem: String) : Judged()

    /**
     * [kind]: 0 applied, 1 kept (an unknown kind), 2 invalid ([reason]). [hash] is set only when the text is not plain
     * UTF-8, so the host must not hash the text itself.
     */
    class Op(
        val actor: String,
        val seq: Long,
        val size: Int,
        val hlc: String,
        val hash: String?,
        val kind: Int,
        val reason: String?,
        val items: List<String>,
        val statements: List<SqlStatement>,
        /** The op itself when it is a valid membership op (kind 0): membership, not the state, reacts to it. */
        val memberOp: com.muvipattern.studio.core.sync.Op? = null,
    ) : Judged()
}

/** Judges one op line: decode, validate, interpret, and turn the delta into the statements that join it. */
fun judgeLine(opText: String): Judged {
    var size = utf8LengthOrMinusOne(opText)
    var op: Op? = if (size >= 0) OpTextReader(opText).read() else null
    var hash: String? = null
    if (op == null) {
        val bytes = opText.encodeToByteArray()
        when (val d = decodeOp(bytes)) {
            is OpDecode.Bad -> return Judged.Malformed(d.problem.name)
            is OpDecode.Ok -> op = d.op
        }
        size = bytes.size
        hash = sha256Hex(bytes)
    }
    return when (val judged = judgeOp(op, size)) {
        is Interpretation.Applied -> Judged.Op(
            op.id.actor, op.id.seq, size, op.hlc.wire(), hash, 0, null,
            judged.delta.items.keys.toList(), SqlState.deltaToSql(judged.delta),
            if (com.muvipattern.studio.core.sync.isMemberKind(op.kind)) op else null,
        )
        is Interpretation.Unknown -> Judged.Op(op.id.actor, op.id.seq, size, op.hlc.wire(), hash, 1, null, emptyList(), emptyList())
        is Interpretation.Invalid -> Judged.Op(op.id.actor, op.id.seq, size, op.hlc.wire(), hash, 2, judged.reason, emptyList(), emptyList())
    }
}
