package com.example.crmapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crmapp.ui.theme.CRMAPPTheme
import com.example.crmapp.ui.theme.GradientBlue
import com.example.crmapp.ui.theme.GradientOrange
import com.example.crmapp.ui.theme.GradientPink
import com.example.crmapp.ui.theme.GradientPurple
import com.example.crmapp.ui.theme.GradientRed
import com.example.crmapp.ui.theme.GradientTeal

import androidx.compose.ui.res.stringResource
import com.example.crmapp.R
import com.example.crmapp.util.CurrencyUtil
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpportunityClick: (Opportunity) -> Unit,
    onNewLeadClick: () -> Unit,
    onAIActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.dashboard_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                item {
                    InsightCard(
                        title = stringResource(R.string.ai_insights),
                        value = stringResource(R.string.close_rate_format, uiState.closeRate),
                        icon = Icons.Default.Insights,
                        gradient = listOf(GradientOrange, GradientPurple)
                    )
                }
                item {
                    InsightCard(
                        title = stringResource(R.string.daily_summary),
                        value = stringResource(R.string.new_leads_format, uiState.newLeadsCount),
                        icon = Icons.Default.GroupAdd,
                        gradient = listOf(GradientTeal, GradientBlue)
                    )
                }
                item {
                    InsightCard(
                        title = stringResource(R.string.top_proposal),
                        value = uiState.topProposalCompany,
                        icon = Icons.Default.Business,
                        gradient = listOf(GradientPink, GradientRed)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    text = stringResource(R.string.new_lead),
                    icon = Icons.Default.GroupAdd,
                    onClick = onNewLeadClick,
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    text = stringResource(R.string.ai_proposal),
                    icon = Icons.Default.AutoAwesome,
                    onClick = onAIActionClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = stringResource(R.string.active_opportunities),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.opportunities.isEmpty()) {
            items(5) {
                OpportunityItemPlaceholder()
            }
        } else {
            items(uiState.opportunities.size) { index ->
                val opportunity = uiState.opportunities[index]
                OpportunityItem(
                    opportunity = opportunity,
                    onClick = { onOpportunityClick(opportunity) }
                )
            }
        }
    }
}

@Composable
fun OpportunityItem(
    opportunity: Opportunity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${opportunity.contactName} (${opportunity.companyName})", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = opportunity.status.name, color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "•", color = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = CurrencyUtil.formatCLP(opportunity.value), color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(8.dp)
                        .background(Color.LightGray, RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(opportunity.closeProbability)
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(GradientOrange, GradientPurple)),
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
            if (opportunity.aiDraftReady) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Draft Ready",
                    tint = GradientPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun InsightCard(
    title: String,
    value: String,
    icon: ImageVector,
    gradient: List<Color>
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(180.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = title,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    Text(
                        text = value,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun OpportunityItemPlaceholder() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Sarah Johnson (Acme Corp)", fontWeight = FontWeight.Bold)
                Text(text = "Negotiation", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                // Progress bar placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(8.dp)
                        .background(Color.LightGray, RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(GradientOrange, GradientPurple)),
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "AI Draft Ready",
                tint = GradientPurple,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun DashboardScreenPreview() {
    CRMAPPTheme {
        // Mock ViewModel or state could be passed here
        Text("Dashboard Preview")
    }
}
