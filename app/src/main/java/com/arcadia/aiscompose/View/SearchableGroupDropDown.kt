package com.arcadia.aiscompose.View

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arcadia.aiscompose.Model.GroupItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableGroupDropdown(
    selectedGroup: String,
    onGroupSelected: (String) -> Unit,
    groupList: List<GroupItem>,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    val filteredGroups = remember(searchText, groupList) {
        groupList.filter {
//            it.contains(searchText, ignoreCase = true)
                group ->
            (group.groupName ?: "").contains(
                searchText,
                ignoreCase = true
            )
        }
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
            if (expanded) {
                searchText = ""
            }
        },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = if (expanded) searchText else selectedGroup,
            onValueChange = {
                searchText = it
                expanded = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
//                    ExposedDropdownMenuAnchorType.PrimaryNotEditable
                ),
            label = { Text("Group Item") },
            placeholder = { Text("Search Group Item") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            singleLine = true,
            colors = ExposedDropdownMenuDefaults.textFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.heightIn(max = 250.dp)
        ) {
            if (filteredGroups.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text("Group tidak ditemukan")
                    },
                    onClick = {
                        expanded = false
                    }
                )
            } else {
                filteredGroups.forEach { group ->
                    DropdownMenuItem(
                        text = {
                            Text(group.groupName?: "")
                        },
                        onClick = {
                            onGroupSelected(group.groupName?: "")
                            searchText = ""
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
