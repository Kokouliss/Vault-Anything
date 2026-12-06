package com.kokouliss.vaultanything.feature.family

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.kokouliss.vaultanything.core.domain.model.ADULT_AGE
import com.kokouliss.vaultanything.core.domain.model.InviteCode
import com.kokouliss.vaultanything.core.domain.model.MILLIS_PER_DAY
import com.kokouliss.vaultanything.core.domain.model.Member
import com.kokouliss.vaultanything.core.domain.model.Role as MemberRole
import com.kokouliss.vaultanything.core.domain.model.normalizeEmail
import com.kokouliss.vaultanything.core.ui.R as CoreR
import com.kokouliss.vaultanything.core.ui.component.AppIcon
import com.kokouliss.vaultanything.core.ui.component.AppIcons
import com.kokouliss.vaultanything.core.ui.component.InitialAvatar
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import ds.tokens.DsSpace

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MembersSheet(
    state: SpaceDetailUiState.Ready,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit,
    onShareCode: () -> Unit,
    onResetCode: () -> Unit,
    onInviteEmail: (String) -> Unit,
    onCancelEmailInvite: (String) -> Unit,
    onSetRole: (memberId: String, MemberRole) -> Unit,
    onSetBirthday: (memberId: String, day: Long?) -> Unit,
    onRemoveMember: (memberId: String) -> Unit,
    onResetPin: (memberId: String) -> Unit,
) {
    val space = state.space
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceBright,
    ) {
        Box {
            Column(
                Modifier
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = DsSpace.space24, end = DsSpace.space24, bottom = DsSpace.space24),
                verticalArrangement = Arrangement.spacedBy(DsSpace.space12),
            ) {
                SectionTitle(stringResource(R.string.feature_family_invite_code_title))
                Hint(stringResource(R.string.feature_family_invite_code_hint))
                SelectionContainer {
                    Text(
                        space.inviteCode,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 4.sp,
                    )
                }
                Hint(stringResource(R.string.feature_family_qr_hint))
                QrCode(InviteCode.link(space.inviteCode), Modifier.size(DsSpace.sizeQr).align(Alignment.CenterHorizontally))
                // Wraps, so both buttons fit at a large font.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(DsSpace.space8), itemVerticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onShareCode) {
                        AppIcon(AppIcons.Share, null, Modifier.padding(end = DsSpace.space8))
                        Text(stringResource(R.string.feature_family_share_code))
                    }
                    // Only the owner may replace the code (enforced by the security rules as well).
                    if (state.isOwner) {
                        TextButton(onClick = onResetCode) { Text(stringResource(R.string.feature_family_reset_code)) }
                    }
                }

                HorizontalDivider()
                SectionTitle(stringResource(R.string.feature_family_invite_by_email_title))
                EmailInviteField(onInviteEmail)
                space.invitedEmails.forEach { email ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(AppIcons.Mail, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            email,
                            Modifier.weight(1f).padding(horizontal = DsSpace.space12),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(onClick = { onCancelEmailInvite(email) }) {
                            AppIcon(AppIcons.Close, stringResource(R.string.feature_family_cancel_invite, email))
                        }
                    }
                }

                HorizontalDivider()
                SectionTitle(stringResource(R.string.feature_family_members_title))
                Hint(stringResource(R.string.feature_family_members_hint))
                space.members.forEach { member ->
                    val isYou = member.id == state.currentUserId
                    val isSpaceOwner = member.id == space.ownerId
                    MemberRow(
                        member = member,
                        isYou = isYou,
                        isSpaceOwner = isSpaceOwner,
                        // An adult decides who else is one. The owner is always an adult, and nobody
                        // changes their own role (the security rules say the same).
                        onSetRole = if (state.isAdult && !isYou && !isSpaceOwner) {
                            { onSetRole(member.id, if (member.role == MemberRole.ADULT) MemberRole.CHILD else MemberRole.ADULT) }
                        } else {
                            null
                        },
                        // A child's birthday, so the server makes them an adult on their 18th (comeOfAge in firebase/functions).
                        onSetBirthday = if (state.isAdult && !isYou && member.role == MemberRole.CHILD) {
                            { day -> onSetBirthday(member.id, day) }
                        } else {
                            null
                        },
                        onRemove = if (state.isOwner && !isSpaceOwner) {
                            { onRemoveMember(member.id) }
                        } else {
                            null
                        },
                        // A child who forgot their PIN gets a new one from an adult (resetPin in firebase/functions says the same).
                        onResetPin = if (state.isAdult && !isYou && member.role == MemberRole.CHILD) {
                            { onResetPin(member.id) }
                        } else {
                            null
                        },
                    )
                }
            }
            SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
        }
    }
}

/** Black on white whatever the theme, because that is what cameras read best. */
@Composable
private fun QrCode(content: String, modifier: Modifier = Modifier) {
    // Size 0 asks for the smallest code: one cell per module plus the quiet border.
    val matrix = remember(content) { QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0) }
    val description = stringResource(R.string.feature_family_qr_description)
    Canvas(modifier.background(Color.White).semantics { contentDescription = description }) {
        val cell = size.minDimension / matrix.width
        for (x in 0 until matrix.width) {
            for (y in 0 until matrix.height) {
                // Half a pixel wider, so rounding leaves no hairlines between dark cells.
                if (matrix[x, y]) drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
            }
        }
    }
}

@Composable
private fun EmailInviteField(onInviteEmail: (String) -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var invited by rememberSaveable { mutableStateOf<String?>(null) }
    // Set when Send is tried with a bad address: the field then explains itself until the address is fixed.
    var showError by rememberSaveable { mutableStateOf(false) }
    val isValid = normalizeEmail(email) != null
    val send = {
        if (isValid) {
            onInviteEmail(email)
            invited = normalizeEmail(email)
            email = ""
        }
        showError = !isValid
    }
    OutlinedTextField(
        value = email,
        onValueChange = { email = it.take(254) },
        label = { Text(stringResource(R.string.feature_family_email_label)) },
        isError = showError && !isValid,
        supportingText = {
            val hint = stringResource(R.string.feature_family_email_hint)
            Text(
                when {
                    showError && !isValid -> stringResource(R.string.feature_family_email_invalid)
                    invited != null -> stringResource(R.string.feature_family_invited, invited.orEmpty()) + " " + hint
                    else -> hint
                },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { send() }),
        trailingIcon = {
            IconButton(onClick = send, enabled = isValid) {
                AppIcon(AppIcons.Send, stringResource(R.string.feature_family_send_invite))
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun MemberRow(
    member: Member,
    isYou: Boolean,
    isSpaceOwner: Boolean,
    onSetRole: (() -> Unit)?,
    onSetBirthday: ((day: Long?) -> Unit)?,
    onRemove: (() -> Unit)?,
    onResetPin: (() -> Unit)?,
) {
    var pickingBirthday by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        InitialAvatar(member.name)
        Column(Modifier.weight(1f).padding(horizontal = DsSpace.space12)) {
            Text(
                if (isYou) stringResource(R.string.feature_family_you, member.name) else member.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val birthday = member.birthDay?.let(LocalDate::ofEpochDay)
            Hint(
                when {
                    isSpaceOwner -> stringResource(R.string.feature_family_owner)
                    member.role == MemberRole.ADULT -> stringResource(R.string.feature_family_adult)
                    // The same day comeOfAge in firebase/functions uses, 29 February included.
                    birthday != null -> stringResource(
                        R.string.feature_family_child_until,
                        birthday.plusYears(ADULT_AGE.toLong()).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)),
                    )
                    else -> stringResource(R.string.feature_family_child)
                },
            )
        }
        if (onSetBirthday != null) {
            IconButton(onClick = { pickingBirthday = true }) {
                AppIcon(AppIcons.Event, stringResource(R.string.feature_family_set_birthday, member.name))
            }
        }
        if (onSetRole != null) {
            val toAdult = member.role == MemberRole.CHILD
            val label = stringResource(if (toAdult) R.string.feature_family_make_adult else R.string.feature_family_make_child, member.name)
            TextButton(onClick = onSetRole, modifier = Modifier.semantics { contentDescription = label }) {
                Text(stringResource(if (toAdult) R.string.feature_family_adult else R.string.feature_family_child))
            }
        }
        if (onResetPin != null) {
            IconButton(onClick = onResetPin) {
                AppIcon(AppIcons.Lock, stringResource(R.string.feature_family_reset_pin, member.name))
            }
        }
        if (onRemove != null) {
            IconButton(onClick = onRemove) {
                AppIcon(AppIcons.Close, stringResource(R.string.feature_family_remove_member, member.name))
            }
        }
    }
    if (pickingBirthday && onSetBirthday != null) {
        // The picker counts in UTC days, which is also how the day is stored.
        val picked = rememberDatePickerState((member.birthDay ?: LocalDate.now().minusYears(ADULT_AGE.toLong()).toEpochDay()) * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { pickingBirthday = false },
            confirmButton = {
                TextButton(onClick = {
                    picked.selectedDateMillis?.let { onSetBirthday(it / MILLIS_PER_DAY) }
                    pickingBirthday = false
                }) { Text(stringResource(CoreR.string.core_ui_save)) }
            },
            dismissButton = {
                if (member.birthDay != null) {
                    TextButton(onClick = {
                        onSetBirthday(null)
                        pickingBirthday = false
                    }) { Text(stringResource(R.string.feature_family_forget_birthday)) }
                }
                TextButton(onClick = { pickingBirthday = false }) { Text(stringResource(CoreR.string.core_ui_cancel)) }
            },
        ) {
            DatePicker(picked, title = { Text(stringResource(R.string.feature_family_set_birthday, member.name), Modifier.padding(start = DsSpace.space24, top = DsSpace.space16)) })
        }
    }
}
