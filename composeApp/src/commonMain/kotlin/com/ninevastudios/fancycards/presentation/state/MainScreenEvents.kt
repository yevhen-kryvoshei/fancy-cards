package com.ninevastudios.fancycards.presentation.state

import fancycards.composeapp.generated.resources.Res
import fancycards.composeapp.generated.resources.err_fail_remove_card
import fancycards.composeapp.generated.resources.err_fail_save_card
import fancycards.composeapp.generated.resources.err_fail_update_card
import fancycards.composeapp.generated.resources.err_no_user
import fancycards.composeapp.generated.resources.err_save_no_card_name
import fancycards.composeapp.generated.resources.err_save_no_card_style
import fancycards.composeapp.generated.resources.msg_card_removed
import fancycards.composeapp.generated.resources.msg_card_saved
import fancycards.composeapp.generated.resources.msg_card_updated
import org.jetbrains.compose.resources.StringResource

sealed interface MainScreenEvents

enum class TextMessage(val messageRes: StringResource) : MainScreenEvents {
    MESSAGE_CARD_SAVED(Res.string.msg_card_saved),
    MESSAGE_CARD_UPDATED(Res.string.msg_card_updated),
    MESSAGE_CARD_REMOVED(Res.string.msg_card_removed),

    ERROR_NO_USER_AVAILABLE(Res.string.err_no_user),
    ERROR_NO_CARD_NAME(Res.string.err_save_no_card_name),
    ERROR_NO_CARD_NUMBER(Res.string.err_save_no_card_name),
    ERROR_NO_CARD_STYLE(Res.string.err_save_no_card_style),
    ERROR_CARD_SAVE_FAIL(Res.string.err_fail_save_card),
    ERROR_CARD_UPDATE_FAIL(Res.string.err_fail_update_card),
    ERROR_CARD_REMOVE_FAIL(Res.string.err_fail_remove_card),
}
