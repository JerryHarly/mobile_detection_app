package com.example.citrus.ui.screens.homepage

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.citrus.BottomBar
import com.example.citrus.R
import com.example.citrus.TopBar
import com.example.citrus.data.Article
import com.example.citrus.data.model.HistoryEntity
import com.example.citrus.data.model.ProfileState
import com.example.citrus.ui.navigation.Screen
import com.example.citrus.ui.screens.deteksi.ScanViewModel
import com.example.citrus.ui.screens.edukasi.EdukasiViewModel
import com.example.citrus.ui.screens.profile.ProfileViewModel
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun HomeScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = hiltViewModel(),
    scanViewModel: ScanViewModel = hiltViewModel(),
    edukasiViewModel: EdukasiViewModel = hiltViewModel()
) {
    val profileState by profileViewModel.profileState.collectAsState()
    val historyList by scanViewModel.historyList.collectAsState(initial = emptyList())
    val articles by edukasiViewModel.articles.collectAsState()

    HomeContent(
        profileState = profileState,
        historyList = historyList,
        articles = articles,
        navController = navController
    )
}

@Composable
fun HomeContent(
    profileState: ProfileState,
    historyList: List<HistoryEntity>,
    articles: List<Article>,
    navController: NavController
) {
    if (profileState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF45624E))
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            item {
                HeaderSection(profileState)
            }
            item {
                SearchBarSection()
            }
            item {
                CarouselSection()
            }
            item {
                LayananSection(navController)
            }
            item {
                RecentHistorySection(historyList, navController)
            }
            item {
                EducationSection(articles, navController)
            }
            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun HeaderSection(profileState: ProfileState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(
                color = Color(0xFF45624E),
                shape = RoundedCornerShape(bottomStart = 50.dp)
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Row(
            modifier = Modifier.padding(top = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = if (profileState.photoUri != null) rememberAsyncImagePainter(profileState.photoUri) else painterResource(id = R.drawable.icon_profile),
                contentDescription = null,
                modifier = Modifier
                    .size(55.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = profileState.name ?: "Nama",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SearchBarSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .offset(y = (-25).dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color.Gray)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cari...", color = Color.Gray, fontSize = 14.sp)
        }
    }
}

@Composable
fun CarouselSection() {
    Carousel(modifier = Modifier
        .fillMaxWidth()
        .height(200.dp))
}

@Composable
fun LayananSection(navController: NavController) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Layanan",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            ServiceIconItem(R.drawable.icon_report, "Edukasi", Color(0xFF768F7E)) { navController.navigate(Screen.Edukasi.route) }
            ServiceIconItem(R.drawable.icon_history, "History", Color(0xFF4B6354)) { navController.navigate(Screen.History.route) }
            ServiceIconItem(Icons.Default.AutoStories, "Katalog", Color(0xFF768F7E)) { navController.navigate(Screen.Katalog.route) }
            ServiceIconItem(Icons.Default.Agriculture, "About", Color(0xFF4B6354)) { navController.navigate(Screen.About.route) }
        }
    }
}

@Composable
fun ServiceIconItem(icon: Any, label: String, backgroundColor: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(elevation = 2.dp, shape = CircleShape) // Shadow diletakkan di awal
                .background(backgroundColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when (icon) {
                is Int -> Image(
                    painter = painterResource(id = icon),
                    contentDescription = label,
                    modifier = Modifier.size(32.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
                is ImageVector -> Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(32.dp),
                    tint = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label, 
            fontSize = 13.sp, 
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

@Composable
fun RecentHistorySection(historyList: List<HistoryEntity>, navController: NavController) {
    if (historyList.isNotEmpty()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Terakhir",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Lihat Semua",
                    fontSize = 12.sp,
                    color = Color(0xFF45624E),
                    modifier = Modifier.clickable { navController.navigate(Screen.History.route) }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            historyList.take(2).forEach { history ->
                HistoryCardMini(history) {
                    navController.navigate("history_detail/${history.id}")
                }
            }
        }
    }
}

@Composable
fun HistoryCardMini(item: HistoryEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFC5D1B5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(File(item.imagePath)),
                contentDescription = null,
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text(text = "Kepercayaan: ${(item.confidence * 100).toInt()}%", fontSize = 12.sp, color = Color.DarkGray)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = CardDefaults.outlinedCardBorder(),
                color = Color.Transparent
            ) {
                Text(
                    text = "Detail",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.Black)
                )
            }
        }
    }
}

@Composable
fun EducationSection(articles: List<Article>, navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Edukasi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "Lihat Semua",
                fontSize = 12.sp,
                color = Color(0xFF45624E),
                modifier = Modifier.clickable { navController.navigate(Screen.Edukasi.route) }
            )
        }
        articles.take(2).forEach { article ->
            EducationCard(
                imageUrl = article.imageUrl,
                title = article.title
            ) {
                navController.navigate(Screen.DetailEdukasi.createRoute(article.id))
            }
        }
    }
}

@Composable
fun EducationCard(imageUrl: String, title: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFC5D1B5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title, 
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold, 
                    fontSize = 14.sp,
                    color = Color.Black
                )
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = CardDefaults.outlinedCardBorder(),
                color = Color.Transparent
            ) {
                Text(
                    text = "Detail",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.Black)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Carousel(modifier: Modifier = Modifier) {
    val images = listOf(R.drawable.carousel_1, R.drawable.carousel_2).takeIf { it.isNotEmpty() } ?: listOf(R.drawable.ic_launcher_foreground)
    val pagerState = rememberPagerState(pageCount = { images.size })
    
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3000)
            if (pagerState.pageCount > 0) {
                val nextPage = (pagerState.currentPage + 1) % pagerState.pageCount
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { currentPage ->
            Card(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxSize(),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Image(
                    painter = painterResource(id = images[currentPage]),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        PageIndicator(images.size, pagerState.currentPage)
    }
}

@Composable
fun PageIndicator(pageCount: Int, currentPage: Int) {
    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.padding(8.dp)) {
        repeat(pageCount) {
            val isSelected = it == currentPage
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .size(width = if (isSelected) 12.dp else 8.dp, height = 8.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFF45624E) else Color.LightGray)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomBar(navController = navController) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            HomeContent(
                profileState = ProfileState(name = "John Doe", email = "john@example.com", isLoading = false),
                historyList = emptyList(),
                articles = emptyList(),
                navController = navController
            )
        }
    }
}
