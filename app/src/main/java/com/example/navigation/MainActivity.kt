package com.example.navigation

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.GravityCompat
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.navigation.databinding.ActivityMainBinding
import com.example.navigation.viewmodels.ListViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private val listViewModel: ListViewModel by viewModels()

    private var searchItem: MenuItem? = null
    private var sortItem: MenuItem? = null
    private var showListActions = false

    private var fabRequested = false

    override fun onCreate(savedInstanceState: Bundle?) {

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            as NavHostFragment
        navController = navHostFragment.navController

        setupWindowInsets()
        setupToolbar()
        setupDrawerMenu()
        setupBottomNavigation()
        setupBackNavigation()
        setupFloatingActionButton()
        setupDestinationListener()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerLayout) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout()
                        or WindowInsetsCompat.Type.ime()
            )
            binding.scaffoldContent.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            binding.navigationView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = bars.top
                bottomMargin = bars.bottom
            }
            WindowInsetsCompat.CONSUMED
        }
    }

    /* TOOLBAR */
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)

        addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.toolbar, menu)

                searchItem = menu.findItem(R.id.action_search)
                sortItem = menu.findItem(R.id.action_sort)

                val searchView = searchItem?.actionView as SearchView
                searchView.queryHint = getString(R.string.search_hint)

                searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextSubmit(query: String?): Boolean {
                        return false
                    }

                    override fun onQueryTextChange(newText: String?): Boolean {
                        if (newText != null)
                            listViewModel.setSearchText(newText)
                        return true
                    }
                })

                updateListActions()
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_sort -> {
                        listViewModel.toggleSortOrder()
                        true
                    }
                    else -> false
                }
            }
        })
    }

    private fun updateListActions() {
        if (!showListActions) searchItem?.collapseActionView()
        searchItem?.isVisible = showListActions
        sortItem?.isVisible = showListActions
    }

    private fun setupDrawerMenu() {
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener { item ->
            val handled = when (item.itemId) {
                R.id.nav_list -> {
                    navigateToSection(R.id.tabFragment)
                    true
                }
                R.id.nav_contact -> {
                    navigateToSection(R.id.contactFragment)
                    true
                }
                R.id.nav_preferences -> {
                    navigateToSection(R.id.preferencesFragment)
                    true
                }
                R.id.nav_logout -> {
                    navController.navigate(R.id.action_global_loginFragment)
                    true
                }
                else -> false
            }
            if (handled) binding.drawerLayout.closeDrawer(GravityCompat.START)
            handled
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.bnm_list -> {
                    navigateToSection(R.id.tabFragment)
                    true
                }
                R.id.bnm_contact -> {
                    navigateToSection(R.id.contactFragment)
                    true
                }
                R.id.bnm_preferences -> {
                    navigateToSection(R.id.preferencesFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun navigateToSection(destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return

        if (destinationId == R.id.tabFragment) {
            if (!navController.popBackStack(R.id.tabFragment, false)) {
                navController.navigate(R.id.tabFragment)
            }
        } else {
            navController.navigate(destinationId, null, navOptions {
                launchSingleTop = true
                popUpTo(R.id.tabFragment) { inclusive = false }
            })
        }
    }

    private fun setupBackNavigation() {
        val drawerBackCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            }
        }
        onBackPressedDispatcher.addCallback(this, drawerBackCallback)

        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                drawerBackCallback.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                drawerBackCallback.isEnabled = false
            }
        })
    }

    private fun setupFloatingActionButton() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                listViewModel.fabVisible.collect { visible ->
                    fabRequested = visible
                    updateFab()
                }
            }
        }
    }

    private fun updateFab() {
        if (showListActions && fabRequested) {
            binding.floatingActionButton.show()
        } else {
            binding.floatingActionButton.hide()
        }
    }

    private fun setupDestinationListener() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val inScaffold = destination.id == R.id.tabFragment
                    || destination.id == R.id.contactFragment
                    || destination.id == R.id.preferencesFragment

            binding.appBarLayout.isVisible = inScaffold
            binding.bottomNavigation.isVisible = inScaffold
            binding.drawerLayout.setDrawerLockMode(
                if (inScaffold) DrawerLayout.LOCK_MODE_UNLOCKED
                else DrawerLayout.LOCK_MODE_LOCKED_CLOSED
            )

            showListActions = destination.id == R.id.tabFragment
            updateListActions()
            updateFab()

            when (destination.id) {
                R.id.tabFragment -> {
                    binding.bottomNavigation.menu.findItem(R.id.bnm_list).isChecked = true
                    binding.navigationView.setCheckedItem(R.id.nav_list)
                }
                R.id.contactFragment -> {
                    binding.bottomNavigation.menu.findItem(R.id.bnm_contact).isChecked = true
                    binding.navigationView.setCheckedItem(R.id.nav_contact)
                }
                R.id.preferencesFragment -> {
                    binding.bottomNavigation.menu.findItem(R.id.bnm_preferences).isChecked = true
                    binding.navigationView.setCheckedItem(R.id.nav_preferences)
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
