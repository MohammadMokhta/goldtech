package com.goldtech.app.presentation.theme

import androidx.compose.ui.graphics.Color
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.PaymentStatus
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.VerificationStatus

data class BadgeColors(val content: Color, val background: Color)

fun OrderStatus.badgeColors(): BadgeColors = when (this) {
    OrderStatus.PAYMENT_FAILED -> BadgeColors(ErrorRed, ErrorSoft)
    OrderStatus.PAID -> BadgeColors(InfoBlue, InfoSoft)
    OrderStatus.PROCESSING -> BadgeColors(WarningAmber, WarningSoft)
    OrderStatus.SHIPPED -> BadgeColors(GoldDark, GoldSoft)
    OrderStatus.DELIVERED -> BadgeColors(SuccessGreen, SuccessSoft)
    OrderStatus.CANCELLED -> BadgeColors(MutedText, CreamDeep)
}

fun ServiceStatus.badgeColors(): BadgeColors = when (this) {
    ServiceStatus.PENDING -> BadgeColors(WarningAmber, WarningSoft)
    ServiceStatus.ACCEPTED -> BadgeColors(InfoBlue, InfoSoft)
    ServiceStatus.IN_PROGRESS -> BadgeColors(GoldDark, GoldSoft)
    ServiceStatus.COMPLETED -> BadgeColors(SuccessGreen, SuccessSoft)
    ServiceStatus.REJECTED -> BadgeColors(ErrorRed, ErrorSoft)
    ServiceStatus.CANCELLED -> BadgeColors(MutedText, CreamDeep)
}

fun VerificationStatus.badgeColors(): BadgeColors = when (this) {
    VerificationStatus.NOT_SUBMITTED -> BadgeColors(MutedText, CreamDeep)
    VerificationStatus.PENDING -> BadgeColors(WarningAmber, WarningSoft)
    VerificationStatus.APPROVED -> BadgeColors(SuccessGreen, SuccessSoft)
    VerificationStatus.REJECTED -> BadgeColors(ErrorRed, ErrorSoft)
}

fun ListingStatus.badgeColors(): BadgeColors = when (this) {
    ListingStatus.PENDING -> BadgeColors(WarningAmber, WarningSoft)
    ListingStatus.APPROVED -> BadgeColors(SuccessGreen, SuccessSoft)
    ListingStatus.REJECTED -> BadgeColors(ErrorRed, ErrorSoft)
    ListingStatus.SOLD -> BadgeColors(InfoBlue, InfoSoft)
    ListingStatus.ARCHIVED -> BadgeColors(MutedText, CreamDeep)
}

fun PaymentStatus.badgeColors(): BadgeColors = when (this) {
    PaymentStatus.PENDING -> BadgeColors(WarningAmber, WarningSoft)
    PaymentStatus.SUCCESS -> BadgeColors(SuccessGreen, SuccessSoft)
    PaymentStatus.FAILED -> BadgeColors(ErrorRed, ErrorSoft)
}
