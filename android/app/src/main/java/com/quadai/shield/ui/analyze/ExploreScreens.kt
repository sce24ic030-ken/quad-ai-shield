package com.quadai.shield.ui.analyze

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quadai.shield.R
import com.quadai.shield.data.Sample
import com.quadai.shield.ui.theme.ArchivoBlack
import com.quadai.shield.ui.theme.QuadCrimson
import com.quadai.shield.ui.theme.QuadInk
import com.quadai.shield.ui.theme.QuadPaperWarm

/** The six message families the checker is built around. */
private enum class ScamType(
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
    val sample: Sample,
) {
    DIGITAL_ARREST(R.string.sample_digital_arrest, R.string.type_digital_body, Sample.DIGITAL_ARREST),
    KYC(R.string.sample_kyc, R.string.type_kyc_body, Sample.KYC),
    COURIER(R.string.sample_courier, R.string.type_courier_body, Sample.COURIER),
    UPI(R.string.sample_upi_refund, R.string.type_upi_body, Sample.UPI_REFUND),
    JOB(R.string.sample_job, R.string.type_job_body, Sample.JOB),
    FAMILY(R.string.sample_family, R.string.type_family_body, Sample.FAMILY),
}

internal fun LazyListScope.scamTypesContent(onTrySample: (Sample) -> Unit) {
    item(key = "types_header") {
        TabHero(
            kicker = stringResource(R.string.types_kicker),
            title = stringResource(R.string.types_title),
            body = stringResource(R.string.types_body),
        )
    }
    ScamType.entries.forEachIndexed { index, type ->
        item(key = "type_${type.name}") {
            ScamTypeCard(number = index + 1, type = type, onTrySample = onTrySample)
        }
    }
    item(key = "types_footer") { Footer() }
}

internal fun LazyListScope.helpContent() {
    item(key = "help_header") {
        TabHero(
            kicker = stringResource(R.string.help_kicker),
            title = stringResource(R.string.help_title),
            body = stringResource(R.string.help_body),
        )
    }
    item(key = "help_card") { HelplineCard() }
    item(key = "help_steps") { HelpStepsCard() }
    item(key = "help_share") { ShareShieldCard() }
    item(key = "help_footer") { Footer() }
}

@Composable
private fun TabHero(kicker: String, title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BrandRow()
        Text(
            text = kicker,
            style = MaterialTheme.typography.labelLarge,
            color = QuadCrimson,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = QuadInk,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ScamTypeCard(number: Int, type: ScamType, onTrySample: (Sample) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(QuadPaperWarm, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = number.toString(),
                        fontFamily = ArchivoBlack,
                        fontSize = 15.sp,
                        color = QuadCrimson,
                    )
                }
                Text(
                    text = stringResource(type.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            Text(
                text = stringResource(type.bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = { onTrySample(type.sample) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.type_try),
                    color = QuadCrimson,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "→", color = QuadCrimson, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HelplineCard() {
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = QuadCrimson,
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.help_call_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onError,
            )
            Text(
                text = stringResource(R.string.help_call_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onError,
            )
            Button(
                onClick = { context.dial("1930") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onError,
                    contentColor = QuadCrimson,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.call_helpline),
                    fontWeight = FontWeight.Bold,
                )
            }
            OutlinedButton(
                onClick = { context.open("https://cybercrime.gov.in") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onError.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text(
                    text = stringResource(R.string.help_report),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun HelpStepsCard() {
    val steps = listOf(
        R.string.help_step_1,
        R.string.help_step_2,
        R.string.help_step_3,
        R.string.help_step_4,
        R.string.help_step_5,
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = QuadPaperWarm),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.help_steps_title),
                style = MaterialTheme.typography.titleLarge,
            )
            steps.forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${index + 1}",
                        fontFamily = ArchivoBlack,
                        fontSize = 16.sp,
                        color = QuadCrimson,
                    )
                    Text(
                        text = stringResource(step),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareShieldCard() {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.help_share_app),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.help_share_app_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { context.shareText(context.getString(R.string.help_share_app_body)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(50),
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.share_warning))
            }
        }
    }
}

private fun Context.dial(number: String) {
    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
}

private fun Context.open(url: String) {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

private fun Context.shareText(text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(send, getString(R.string.help_share_app)))
}
