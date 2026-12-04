package app.template.patches.callrecorder

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.CALLRECORDER_SGS_COMPATIBILITY

@Suppress("unused")
val callRecorderSgsUnlockPatch = bytecodePatch(
    name = "Unlock Premium (Samsung)",
    description = "Unlocks Premium Features in Cube ACR Samsung (com.catalinagroup.callrecorder.sgs).",
    default = true
) {
    compatibleWith(CALLRECORDER_SGS_COMPATIBILITY)

    execute {
        // System A: Samsung IAP gates on Lk41; (h()Z and i()Z)
        SgsIabHasPurchaseFingerprint
            .match(classDefBy(SgsIabHasPurchaseFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                removeInstructions(0, instructions.count())
                addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            }

        SgsIabHasPurchaseTokenFingerprint
            .match(classDefBy(SgsIabHasPurchaseTokenFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                removeInstructions(0, instructions.count())
                addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            }

        // System B: PremiumRewardState & limits
        RewardIsActiveInstanceFingerprint
            .match(classDefBy(RewardIsActiveInstanceFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                removeInstructions(0, instructions.count())
                addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            }

        RewardIsActiveStaticFingerprint
            .match(classDefBy(RewardIsActiveStaticFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                removeInstructions(0, instructions.count())
                addInstructions(0, "const/4 v0, 0x1\nreturn v0")
            }

        IsMaxViewsLimitReachedFingerprint
            .match(classDefBy(IsMaxViewsLimitReachedFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                removeInstructions(0, instructions.count())
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }

        // CallRecording.shouldDiscard(J)Z — HAS try/catch: prepend only
        SgsShouldDiscardFingerprint
            .match(classDefBy(SgsShouldDiscardFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }

        // shouldShowPromo(Context, Preferences)Pair — HAS try/catch: prepend only
        ShouldShowPromoFingerprint
            .match(classDefBy(ShouldShowPromoFingerprint.definingClass!!))
            .method
            .apply {
                if (implementation == null) return@apply
                addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
            }
    }
}