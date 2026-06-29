package pdm.proj.reversi.ui.about

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pdm.proj.reversi.R
import pdm.proj.reversi.ui.about.AuthorData.tpEmail
import pdm.proj.reversi.ui.about.AuthorData.tpSocials
import pdm.proj.reversi.ui.common.custom.Background
import pdm.proj.reversi.ui.common.custom.CustomTopAppBar
import pdm.proj.reversi.ui.common.theme.ReversiTheme


/**
 * Tags used to identify the components of the AboutScreen in automated tests
 */
const val ABOUT_SCREEN_TEST_TAG = "AboutScreenTestTag"
const val AUTHOR_INFO_TEST_TAG = "AuthorInfoTestTag"
const val SOCIALS_ELEMENT_TEST_TAG = "SocialsElementTestTag"
const val EMAIL_SUBJECT = "About the Reversi App"

typealias SocialLinks = List<SocialInfo>

// Mapping of author names to drawable resource IDs
private val authorIcons = mapOf(
    "tomás_pereira" to R.drawable.tomas_pereira,
    "tomás_rocha" to R.drawable.tomas_rocha,
    "miguel_sanches" to R.drawable.miguel_sanches
)

/**
 * Used to represent information about a social network in the about screen
 * @param link the link to the social network
 * @param imageId the id of the image to be displayed
 */
data class SocialInfo(val link: Uri, @DrawableRes val imageId: Int)

/**
 * Root composable for the about screen, the one that displays information about the app.
 * @param onNavigateBack the callback to be invoked when the user requests to go back to the
 * previous screen
 * @param onSendEmailRequested the callback to be invoked when the user requests to send an email
 * @param onOpenUrlRequested the callback to be invoked when the user requests to open an url
 * @param socials the mapping of authors to their social networks
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit,
    onSendEmailRequested: (String) -> Unit = { },
    onOpenUrlRequested: (Uri) -> Unit = { },
    socials: Map<String, SocialLinks>,
    emails: Map<String, String>
) {
    val authors = stringResource(R.string.authors).split(", ")

    ReversiTheme {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag(ABOUT_SCREEN_TEST_TAG),
            topBar = { CustomTopAppBar("About us") { onNavigateBack() } }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(Background()),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Meet the team",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )

                AuthorProfiles(
                    authors = authors,
                    socials = socials,
                    emails = emails,
                    onSendEmailRequested = onSendEmailRequested,
                    onOpenUrlRequested = onOpenUrlRequested
                )
            }
        }
    }
}

@Composable
fun AuthorProfiles(
    authors: List<String>,
    socials: Map<String, SocialLinks>,
    emails: Map<String, String>,
    onSendEmailRequested: (String) -> Unit,
    onOpenUrlRequested: (Uri) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        authors.forEach { author ->
            val socialLinks = socials[author] ?: throw IllegalArgumentException("$author not found")
            val email = emails[author] ?: throw IllegalArgumentException("$author not found")
            AuthorProfile(
                author = author,
                socials = socialLinks,
                email = email,
                onSendEmailRequested = { onSendEmailRequested(author) },
                onOpenUrlRequested = onOpenUrlRequested
            )
        }
    }
}

@Composable
fun AuthorProfile(
    author: String,
    socials: SocialLinks,
    email: String,
    onSendEmailRequested: (String) -> Unit,
    onOpenUrlRequested: (Uri) -> Unit
) {
    Box(
        modifier = Modifier
            .padding(16.dp)
            .width(IntrinsicSize.Max) // Ensures the box size adapts to its content
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.testTag(AUTHOR_INFO_TEST_TAG)
        ) {
            Image(
                painter = painterResource(getIcon(author)),
                contentDescription = "Send email to $author",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .sizeIn(50.dp, 50.dp, 100.dp, 100.dp)
                    .shadow(10.dp, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clip(CircleShape)
                    .clickable { onSendEmailRequested(email) }
            )
            Text(text = author, style = MaterialTheme.typography.titleLarge)
            Socials(socials) { url -> onOpenUrlRequested(url) }
        }
    }

}

private fun getIcon(author: String): Int {
    val resourceName = author.lowercase().replace(" ", "_")
    return authorIcons[resourceName] ?: throw IllegalArgumentException("$author not found")
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Socials(socials: List<SocialInfo>, onOpenRequested: (Uri) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        socials.forEach { social ->
            Social(social.imageId) { onOpenRequested(social.link) }
        }
    }
}

// Supports Discord, Github, Youtube
@Composable
private fun Social(@DrawableRes id: Int, onClick: () -> Unit) {
    Image(
        painter = painterResource(id = id),
        contentDescription = null,
        modifier = Modifier
            .sizeIn(maxWidth = 40.dp)
            .testTag(SOCIALS_ELEMENT_TEST_TAG)
            .clickable { onClick() }
    )
}


// Preview functions
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun InfoScreenPreview() {
    AuthorProfile(
        author = "Tomás Pereira",
        socials = tpSocials,
        email = tpEmail,
        onSendEmailRequested = { },
        onOpenUrlRequested = { }
    )
}

@Preview
@Composable
fun SocialsPreview() {
    ReversiTheme {
        Socials(
            socials = tpSocials,
            onOpenRequested = { },
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AboutScreenPreview() {
    ReversiTheme {
        AboutScreen(
            onNavigateBack = { },
            onSendEmailRequested = { },
            onOpenUrlRequested = { },
            socials = AuthorData.socials,
            emails = AuthorData.emails
        )
    }
}