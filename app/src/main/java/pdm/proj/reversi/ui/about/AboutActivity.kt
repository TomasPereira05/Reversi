package pdm.proj.reversi.ui.about

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import pdm.proj.reversi.R
import pdm.proj.reversi.TAG
import pdm.proj.reversi.ui.common.theme.ReversiTheme

class AboutActivity : ComponentActivity() {

    companion object {
        fun navigateTo(origin: Activity) {
            val intent = Intent(origin, AboutActivity::class.java)
            origin.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.v(TAG, "AboutActivity.onCreate")
        setContent {
            ReversiTheme {
                AboutScreen(
                    onNavigateBack = { finish() },
                    onSendEmailRequested = { sendEmail(it) },
                    onOpenUrlRequested = { openURL(it) },
                    socials = AuthorData.socials,
                    emails = AuthorData.emails
                )
            }
        }
    }

    fun sendEmail(email: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
                putExtra(Intent.EXTRA_SUBJECT, EMAIL_SUBJECT)
            }

            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "Failed to send email", e)
            Toast
                .makeText(
                    this,
                    R.string.activity_info_no_suitable_app,
                    Toast.LENGTH_LONG
                )
                .show()
        }
    }

    fun openURL(url: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, url)
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "Failed to open URL", e)
            Toast
                .makeText(
                    this,
                    R.string.activity_info_no_suitable_app,
                    Toast.LENGTH_LONG
                )
                .show()
        }
    }
}


object AuthorData {
    val socials = mapOf(
        "Tomás Pereira" to listOf(
            SocialInfo(
                link = Uri.parse("https://www.youtube.com/@12_sweezy80"),
                imageId = R.drawable.youtube_icon
            ),
            SocialInfo(
                link = Uri.parse("https://discord.com/users/326756974739980294"),
                imageId = R.drawable.discord_icon
            ),
            SocialInfo(
                link = Uri.parse("https://github.com/TomasPereira05"),
                imageId = R.drawable.github_icon
            )
        ),
        "Tomás Rocha" to listOf(
            SocialInfo(
                link = Uri.parse("https://discord.com/users/679065237277638698"),
                imageId = R.drawable.discord_icon
            ),
            SocialInfo(
                link = Uri.parse("https://github.com/Rotchezz"),
                imageId = R.drawable.github_icon
            )
        ),
        "Miguel Sanches" to listOf(
            SocialInfo(
                link = Uri.parse("https://discord.com/users/387733375064080396"),
                imageId = R.drawable.discord_icon
            ),
            SocialInfo(
                link = Uri.parse("https://github.com/sancheslfl/"),
                imageId = R.drawable.github_icon
            )
        )
    )

    val emails = mapOf(
        "Tomás Pereira" to "49486@alunos.isel.pt",
        "Tomás Rocha" to "49481@alunos.isel.pt",
        "Miguel Sanches" to "49337@alunos.isel.pt"
    )

    // Preview getters corresponding to Tomás Pereira
    val tpSocials get() = socials["Tomás Pereira"] ?: emptyList()
    val tpEmail get() = emails["Tomás Pereira"] ?: ""
}