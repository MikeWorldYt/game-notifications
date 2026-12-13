// User-facing SKPORT failures; messages carry no token or account data so they are safe to show and store.
package com.gamenotif.app.skport

import com.gamenotif.app.link.LinkException

enum class SkportError(val message: String) {
    TOKEN_INVALID("SKPORT token is invalid or expired. Copy ACCOUNT_TOKEN again from skport.com."),
    SESSION_EXPIRED("SKPORT session expired and could not be renewed. Copy ACCOUNT_TOKEN again from skport.com."),
    NO_ROLE("No Arknights: Endfield character is bound to this SKPORT account."),
    NETWORK("Could not reach SKPORT."),
    UNEXPECTED("SKPORT returned an unexpected answer."),
}

class SkportException(val error: SkportError, detail: String? = null) :
    LinkException(error.name, if (detail == null) error.message else "${error.message} ($detail)")
