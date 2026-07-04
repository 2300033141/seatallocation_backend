// Base URL for API calls
const API_BASE = '/api';

// Global state to track selected seats
let selectedSeats = [];

// Initialize Page Logic on DOM Content Loaded
document.addEventListener('DOMContentLoaded', () => {
    // Determine which page is currently loaded and run appropriate setup
    if (document.getElementById('seatingGrid')) {
        initSeatMapPage();
    }
    if (document.getElementById('bookingForm')) {
        initBookingPage();
    }
    if (document.getElementById('dashboardStats')) {
        initDashboardPage();
    }
});

// ==========================================
// TOAST NOTIFICATIONS UTIL
// ==========================================
function showToast(message, type = 'success') {
    // Create toast container if not exists
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    
    const icon = type === 'success' ? '✓' : '✗';
    toast.innerHTML = `
        <span class="toast-icon">${icon}</span>
        <span class="toast-message">${message}</span>
    `;

    container.appendChild(toast);
    
    // Animate in
    setTimeout(() => {
        toast.classList.add('show');
    }, 50);

    // Remove after 4 seconds
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => {
            toast.remove();
        }, 400);
    }, 4000);
}

// ==========================================
// SEAT MAP PAGE LOGIC
// ==========================================
async function initSeatMapPage() {
    selectedSeats = [];
    updateSelectedSeatsDisplay();
    await renderSeatMap();

    // Hook up reset button if it exists on seatmap page
    const resetBtn = document.getElementById('resetSeatsBtn');
    if (resetBtn) {
        resetBtn.addEventListener('click', async () => {
            if (confirm('Are you sure you want to reset all seats and clear all booking records?')) {
                try {
                    const response = await fetch(`${API_BASE}/seats/reset`, { method: 'PUT' });
                    const data = await response.json();
                    showToast(data.message || 'Seats reset successfully!');
                    selectedSeats = [];
                    updateSelectedSeatsDisplay();
                    await renderSeatMap();
                } catch (error) {
                    showToast('Failed to reset seats: ' + error.message, 'error');
                }
            }
        });
    }

    // Direct book button from seat map page (if they selected seats manually)
    const bookSelectedBtn = document.getElementById('bookSelectedBtn');
    if (bookSelectedBtn) {
        bookSelectedBtn.addEventListener('click', () => {
            if (selectedSeats.length === 0) {
                showToast('Please select at least one seat first.', 'error');
                return;
            }
            // Store selected seats in localStorage and redirect to booking page
            localStorage.setItem('preselectedSeats', JSON.stringify(selectedSeats));
            window.location.href = 'booking.html';
        });
    }
}

async function renderSeatMap() {
    const seatingGrid = document.getElementById('seatingGrid');
    if (!seatingGrid) return;

    try {
        const response = await fetch(`${API_BASE}/seats`);
        if (!response.ok) throw new Error('Failed to fetch seat layout');
        
        const seats = await response.json();
        
        // Clear grid
        seatingGrid.innerHTML = '';

        // Rows are A to H
        const rows = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'];
        
        rows.forEach(row => {
            // 1. Add Row Label (A, B, C...)
            const label = document.createElement('div');
            label.className = 'row-label';
            label.innerText = row;
            seatingGrid.appendChild(label);

            // Filter seats for this row
            const rowSeats = seats.filter(s => s.rowName === row);
            
            // Sort by seat number to display 1-10 in order
            rowSeats.sort((a, b) => a.seatNumber - b.seatNumber);

            // 2. Add 10 Seats
            rowSeats.forEach(seat => {
                const seatBtn = document.createElement('button');
                seatBtn.className = `seat ${seat.status.toLowerCase()}`;
                seatBtn.dataset.identifier = seat.seatIdentifier;
                seatBtn.innerText = seat.seatNumber;
                seatBtn.title = `Seat ${seat.seatIdentifier} (${seat.status})`;

                // Maintain selection if page is re-rendered
                if (selectedSeats.includes(seat.seatIdentifier)) {
                    seatBtn.className = 'seat selected';
                }

                // Attach click event for selecting available seats
                if (seat.status === 'AVAILABLE') {
                    seatBtn.addEventListener('click', () => {
                        toggleSeatSelection(seat.seatIdentifier, seatBtn);
                    });
                } else {
                    seatBtn.disabled = true;
                }

                seatingGrid.appendChild(seatBtn);
            });
        });

    } catch (error) {
        showToast('Error loading seat map: ' + error.message, 'error');
    }
}

function toggleSeatSelection(seatIdentifier, seatElement) {
    const index = selectedSeats.indexOf(seatIdentifier);
    if (index > -1) {
        selectedSeats.splice(index, 1);
        seatElement.classList.remove('selected');
        seatElement.classList.add('available');
    } else {
        selectedSeats.push(seatIdentifier);
        seatElement.classList.remove('available');
        seatElement.classList.add('selected');
    }
    updateSelectedSeatsDisplay();
}

function updateSelectedSeatsDisplay() {
    const summarySpan = document.getElementById('selectedSeatsSummary');
    if (summarySpan) {
        if (selectedSeats.length > 0) {
            summarySpan.innerText = selectedSeats.sort().join(', ');
        } else {
            summarySpan.innerText = 'None';
        }
    }
}

// ==========================================
// BOOKING PAGE LOGIC
// ==========================================
function initBookingPage() {
    selectedSeats = [];
    
    // Check if seats were pre-selected from seatmap page
    const preselected = localStorage.getItem('preselectedSeats');
    if (preselected) {
        try {
            selectedSeats = JSON.parse(preselected);
            localStorage.removeItem('preselectedSeats'); // consume it
            updateBookingSummary();
        } catch (e) {
            console.error('Error parsing preselected seats', e);
        }
    }

    // Set today's date as default in form
    const dateInput = document.getElementById('showDate');
    if (dateInput) {
        const today = new Date().toISOString().split('T')[0];
        dateInput.value = today;
    }

    // Load available seat count to check
    renderSeatMapSmall();

    // Hook up search button
    const searchBtn = document.getElementById('searchContiguousBtn');
    if (searchBtn) {
        searchBtn.addEventListener('click', async (e) => {
            e.preventDefault();
            await performContiguousSearch();
        });
    }

    // Hook up form submission
    const bookingForm = document.getElementById('bookingForm');
    if (bookingForm) {
        bookingForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            await handleBookingSubmit();
        });
    }
}

async function renderSeatMapSmall() {
    // Redraws layout on the booking page so users see changes real-time
    const seatingGrid = document.getElementById('seatingGrid');
    if (!seatingGrid) return;
    
    await renderSeatMap();
}

async function performContiguousSearch() {
    const countInput = document.getElementById('numSeats');
    const rowInput = document.getElementById('preferredRow');
    
    const count = parseInt(countInput.value, 10);
    const preferredRow = rowInput.value.trim().toUpperCase();

    if (isNaN(count) || count <= 0) {
        showToast('Please enter a valid seat count greater than 0.', 'error');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/seats/search`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                count: count,
                preferredRow: preferredRow || null
            })
        });

        if (!response.ok) {
            const err = await response.json();
            throw new Error(err.message || 'Seat allocation search failed');
        }

        const foundSeats = await response.json();
        
        // Auto-select these found seats!
        selectedSeats = foundSeats.map(s => s.seatIdentifier);
        updateBookingSummary();
        
        // Refresh the seat map UI to highlight selected seats
        await renderSeatMapSmall();
        
        showToast(`Found and selected ${count} contiguous seats: ${selectedSeats.join(', ')}`);

    } catch (error) {
        showToast(error.message, 'error');
    }
}

function updateBookingSummary() {
    updateSelectedSeatsDisplay();
    
    const countSpan = document.getElementById('summaryCount');
    const seatsSpan = document.getElementById('summarySeats');
    const priceSpan = document.getElementById('summaryPrice');
    
    if (countSpan) countSpan.innerText = selectedSeats.length;
    if (seatsSpan) seatsSpan.innerText = selectedSeats.sort().join(', ');
    
    // Ticket pricing details (hypothetical 12.00 per ticket)
    if (priceSpan) {
        const price = selectedSeats.length * 12.00;
        priceSpan.innerText = `$${price.toFixed(2)}`;
    }
}

// Intercept toggle seat selection logic to update booking summaries on booking.html
const originalToggleSeatSelection = toggleSeatSelection;
toggleSeatSelection = function(seatIdentifier, seatElement) {
    originalToggleSeatSelection(seatIdentifier, seatElement);
    if (document.getElementById('bookingForm')) {
        updateBookingSummary();
    }
};

async function handleBookingSubmit() {
    const customerName = document.getElementById('customerName').value.trim();
    const email = document.getElementById('email').value.trim();
    const phone = document.getElementById('phone').value.trim();
    const movieName = document.getElementById('movieName').value;
    const showDate = document.getElementById('showDate').value;
    const showTime = document.getElementById('showTime').value;

    // Standard client side validations
    if (!customerName) {
        showToast('Customer Name is required', 'error');
        return;
    }
    if (!email || !email.includes('@')) {
        showToast('Valid Email is required', 'error');
        return;
    }
    if (!phone) {
        showToast('Phone number is required', 'error');
        return;
    }
    if (selectedSeats.length === 0) {
        showToast('Please select seats by clicking on the map or using Search.', 'error');
        return;
    }

    const payload = {
        customerName,
        email,
        phone,
        movieName,
        showDate,
        showTime,
        seatNumbers: selectedSeats
    };

    try {
        const response = await fetch(`${API_BASE}/bookings`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!response.ok) {
            const err = await response.json();
            throw new Error(err.message || 'Double booking error or seat invalid.');
        }

        const booking = await response.json();
        showToast(`Booking Successful! Order ID: ${booking.bookingId}`);
        
        // Reset selections
        selectedSeats = [];
        updateBookingSummary();
        
        // Reset form input
        document.getElementById('customerName').value = '';
        document.getElementById('email').value = '';
        document.getElementById('phone').value = '';
        
        // Refresh layout
        await renderSeatMapSmall();

        // Redirect to dashboard after a delay to view statistics
        setTimeout(() => {
            window.location.href = 'dashboard.html';
        }, 1500);

    } catch (error) {
        showToast('Booking failed: ' + error.message, 'error');
    }
}

// ==========================================
// DASHBOARD LOGIC
// ==========================================
async function initDashboardPage() {
    await loadDashboardStats();
    await loadRecentBookings();
}

async function loadDashboardStats() {
    try {
        const response = await fetch(`${API_BASE}/seats/occupancy`);
        if (!response.ok) throw new Error('Failed to load metrics');
        
        const data = await response.json();

        // Populate elements
        document.getElementById('totalSeatsVal').innerText = data.totalSeats;
        document.getElementById('bookedSeatsVal').innerText = data.bookedSeats;
        document.getElementById('availableSeatsVal').innerText = data.availableSeats;
        document.getElementById('occupancyVal').innerText = `${data.occupancyPercentage}%`;

        // Update progress bar
        const progressFill = document.getElementById('occupancyProgress');
        if (progressFill) {
            progressFill.style.width = `${data.occupancyPercentage}%`;
        }

    } catch (error) {
        showToast('Failed to load occupancy stats: ' + error.message, 'error');
    }
}

async function loadRecentBookings() {
    const tbody = document.getElementById('bookingsTableBody');
    if (!tbody) return;

    try {
        const response = await fetch(`${API_BASE}/bookings`);
        if (!response.ok) throw new Error('Failed to load recent bookings');

        const bookings = await response.json();
        tbody.innerHTML = '';

        if (bookings.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: var(--text-muted);">No bookings found yet.</td></tr>';
            return;
        }

        bookings.forEach(booking => {
            const tr = document.createElement('tr');
            
            // Format time
            const bookingDate = new Date(booking.bookingTime);
            const formattedTime = bookingDate.toLocaleDateString() + ' ' + bookingDate.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});

            tr.innerHTML = `
                <td><strong>#${booking.bookingId}</strong></td>
                <td>${escapeHTML(booking.customerName)}</td>
                <td>${escapeHTML(booking.movieName)}</td>
                <td>${booking.showDate} (${booking.showTime.substring(0,5)})</td>
                <td><span style="color: var(--color-selected); font-weight: 500;">${booking.seatNumbers}</span></td>
                <td>${booking.totalSeats}</td>
                <td>${formattedTime}</td>
            `;
            tbody.appendChild(tr);
        });

    } catch (error) {
        showToast('Failed to load booking history: ' + error.message, 'error');
    }
}

// Helper to escape HTML to prevent XSS
function escapeHTML(str) {
    return str.replace(/[&<>'"]/g, 
        tag => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            "'": '&#39;',
            '"': '&quot;'
        }[tag] || tag)
    );
}
