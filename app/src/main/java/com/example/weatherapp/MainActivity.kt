package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WeatherScreen()
        }
    }
}

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = viewModel()
) {

    LaunchedEffect(Unit) {
        viewModel.loadDefaultCity()
    }

    val popularCities = listOf(
        "Bhubaneswar",
        "Delhi",
        "Mumbai",
        "Bangalore",
        "Chennai",
        "Hyderabad",
        "Kolkata",
        "Pune"
    )

    val bgColors = remember(viewModel.weatherData) {

        viewModel.weatherData?.let {
            viewModel.getBackgroundColors(
                it.weather[0].main
            )
        } ?: listOf(
            Color(0xFF1565C0),
            Color(0xFF42A5F5),
            Color(0xFF90CAF9)
        )
    }

    val c1 by animateColorAsState(
        targetValue = bgColors[0],
        animationSpec = tween(1000),
        label = ""
    )

    val c2 by animateColorAsState(
        targetValue = bgColors[1],
        animationSpec = tween(1000),
        label = ""
    )

    val c3 by animateColorAsState(
        targetValue = bgColors[2],
        animationSpec = tween(1000),
        label = ""
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(c1, c2, c3)
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(40.dp)
            )

            Text(
                text = "WeatherWise",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Live Weather Updates",
                color = Color.White.copy(0.7f)
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    value = viewModel.cityInput,

                    onValueChange = {
                        viewModel.cityInput = it
                    },

                    modifier =
                        Modifier.weight(1f),

                    placeholder = {
                        Text("Enter City")
                    }
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                IconButton(
                    onClick = {
                        viewModel.getWeather(
                            viewModel.cityInput
                        )
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Search,

                        contentDescription =
                            "Search"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            LazyRow {

                items(popularCities) { city ->

                    AssistChip(
                        onClick = {
                            viewModel.cityInput =
                                city

                            viewModel.getWeather(city)
                        },

                        label = {
                            Text(city)
                        }
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )
            if (viewModel.isLoading) {

                CircularProgressIndicator(
                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Loading weather...",
                    color = Color.White
                )
            }

            if (viewModel.errorMessage.isNotEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = viewModel.errorMessage,
                        modifier = Modifier.padding(16.dp),
                        color = Color.Red
                    )
                }
            }

            viewModel.weatherData?.let { data ->

                val weatherEmoji =
                    viewModel.getWeatherEmoji(
                        data.weather[0].main
                    )

                val tempColor =
                    viewModel.getTempColor(
                        data.main.temp
                    )

                val tip =
                    viewModel.getWeatherTip(
                        data.weather[0].main,
                        data.main.temp
                    )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "${data.name}, ${data.sys.country}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = weatherEmoji,
                            fontSize = 70.sp
                        )

                        Text(
                            text = data.weather[0]
                                .description
                                .replaceFirstChar {
                                    it.uppercase()
                                }
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "${data.main.temp.toInt()}°C",
                            fontSize = 60.sp,
                            color = tempColor,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Feels Like ${data.main.feels_like.toInt()}°C"
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Today's Tip",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(tip)
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    DetailCard(
                        title = "Humidity",
                        value = "${data.main.humidity}%",
                        modifier = Modifier.weight(1f)
                    )

                    DetailCard(
                        title = "Wind",
                        value = "${data.wind.speed} m/s",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    DetailCard(
                        title = "Pressure",
                        value = "${data.main.pressure} hPa",
                        modifier = Modifier.weight(1f)
                    )

                    DetailCard(
                        title = "Visibility",
                        value = "${data.visibility / 1000} km",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "🌅",
                                fontSize = 30.sp
                            )

                            Text("Sunrise")

                            Text(
                                viewModel.formatTime(
                                    data.sys.sunrise
                                )
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "🌇",
                                fontSize = 30.sp
                            )

                            Text("Sunset")

                            Text(
                                viewModel.formatTime(
                                    data.sys.sunset
                                )
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )
        }
    }
}

@Composable
fun DetailCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(value)
        }
    }
}