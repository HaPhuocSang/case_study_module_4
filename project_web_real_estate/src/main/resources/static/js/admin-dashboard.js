document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("form[data-confirm]").forEach(form => {
        form.addEventListener("submit", function (e) {
            const message = form.dataset.confirm;

            if (!window.confirm(message)) {
                e.preventDefault();
            }
        });
    });
    // ==========================================
    // 1. KIỂM TRA CHART.JS
    // ==========================================
    if (typeof Chart === "undefined") {
        console.error("Không tải được thư viện Chart.js!");
        return;
    }

    // ==========================================
    // 2. LẤY DỮ LIỆU TỪ THYMELEAF
    // ==========================================
    const counts = Array.isArray(window.monthlyCounts)
        ? window.monthlyCounts.map(value => Number(value) || 0)
        : [];

    const rows = Array.isArray(window.transactionRows)
        ? window.transactionRows
        : [];

    console.log("Số giao dịch theo tháng:", counts);
    console.log("Danh sách giao dịch:", rows);

    const monthLabels = [
        "Tháng 1", "Tháng 2", "Tháng 3",
        "Tháng 4", "Tháng 5", "Tháng 6",
        "Tháng 7", "Tháng 8", "Tháng 9",
        "Tháng 10", "Tháng 11", "Tháng 12"
    ];

    // ==========================================
    // 3. HÀM CHUYỂN NGÀY THÀNH THÁNG
    // ==========================================
    function getMonth(dateValue) {
        if (!dateValue) return -1;

        // LocalDate có thể được serialize thành chuỗi yyyy-MM-dd
        if (typeof dateValue === "string") {
            const parts = dateValue.split("-");

            if (parts.length >= 2) {
                return Number(parts[1]) - 1;
            }
        }

        // Hỗ trợ trường hợp ngày được serialize thành [year, month, day]
        if (Array.isArray(dateValue) && dateValue.length >= 2) {
            return Number(dateValue[1]) - 1;
        }

        // Hỗ trợ đối tượng ngày
        const date = new Date(dateValue);

        if (!isNaN(date.getTime())) {
            return date.getMonth();
        }

        return -1;
    }

    // ==========================================
    // 4. TÍNH DOANH THU THEO TỪNG THÁNG
    // ==========================================
    const monthlyIncome = new Array(12).fill(0);

    rows.forEach(transaction => {
        const month = getMonth(transaction.date);
        const income = Number(transaction.income) || 0;

        if (month >= 0 && month < 12) {
            monthlyIncome[month] += income;
        }
    });

    console.log("Doanh thu theo tháng:", monthlyIncome);

    // ==========================================
    // 5. ĐỊNH DẠNG TIỀN VIỆT NAM
    // ==========================================
    function formatMoney(value) {
        return new Intl.NumberFormat("vi-VN", {
            maximumFractionDigits: 0
        }).format(value) + " ₫";
    }

    // ==========================================
    // 6. BIỂU ĐỒ DOANH THU
    // ==========================================
    const revenueCanvas = document.getElementById("revenueChart");

    if (revenueCanvas) {
        new Chart(revenueCanvas, {
            type: "line",

            data: {
                labels: monthLabels,

                datasets: [{
                    label: "Hoa hồng",
                    data: monthlyIncome,

                    borderColor: "#3979e8",
                    backgroundColor: "rgba(57, 121, 232, 0.12)",

                    borderWidth: 3,
                    pointRadius: 4,
                    pointHoverRadius: 7,
                    pointBackgroundColor: "#ffffff",
                    pointBorderColor: "#3979e8",
                    pointBorderWidth: 2,

                    fill: true,
                    tension: 0.4
                }]
            },

            options: {
                responsive: true,
                maintainAspectRatio: false,

                interaction: {
                    intersect: false,
                    mode: "index"
                },

                plugins: {
                    legend: {
                        display: true,
                        position: "top",
                        align: "start"
                    },

                    tooltip: {
                        callbacks: {
                            label: function (context) {
                                return "Hoa hồng: " +
                                    formatMoney(context.parsed.y);
                            }
                        }
                    }
                },

                scales: {
                    y: {
                        beginAtZero: true,

                        ticks: {
                            callback: function (value) {
                                if (value >= 1000000000) {
                                    return (value / 1000000000).toFixed(1) + " tỷ";
                                }

                                if (value >= 1000000) {
                                    return (value / 1000000).toFixed(0) + " tr";
                                }

                                return value.toLocaleString("vi-VN");
                            }
                        },

                        grid: {
                            color: "#edf0f5"
                        }
                    },

                    x: {
                        grid: {
                            display: false
                        }
                    }
                }
            }
        });
    }

    // ==========================================
    // 7. BIỂU ĐỒ SỐ GIAO DỊCH
    // ==========================================
    const monthlyCanvas = document.getElementById("monthlyChart");

    if (monthlyCanvas) {
        const monthlyData = Array.from(
            { length: 12 },
            (_, index) => Number(counts[index]) || 0
        );

        new Chart(monthlyCanvas, {
            type: "bar",

            data: {
                labels: monthLabels,

                datasets: [{
                    label: "Số giao dịch thành công",
                    data: monthlyData,

                    backgroundColor: "rgba(57, 121, 232, 0.75)",
                    hoverBackgroundColor: "#245fc5",

                    borderRadius: 7,
                    borderSkipped: false,

                    maxBarThickness: 35
                }]
            },

            options: {
                responsive: true,
                maintainAspectRatio: false,

                plugins: {
                    legend: {
                        display: false
                    },

                    tooltip: {
                        callbacks: {
                            label: function (context) {
                                return context.parsed.y + " giao dịch";
                            }
                        }
                    }
                },

                scales: {
                    y: {
                        beginAtZero: true,

                        ticks: {
                            precision: 0,
                            stepSize: 1
                        },

                        grid: {
                            color: "#edf0f5"
                        }
                    },

                    x: {
                        grid: {
                            display: false
                        }
                    }
                }
            }
        });
    }

    // ==========================================
    // 8. SIDEBAR RESPONSIVE
    // ==========================================
    const sidebar = document.getElementById("adminSidebar");
    const sidebarToggle = document.getElementById("sidebarToggle");

    if (sidebar && sidebarToggle) {
        sidebarToggle.addEventListener("click", function () {
            sidebar.classList.toggle("open");
        });

        document.addEventListener("click", function (event) {
            if (
                window.innerWidth <= 900 &&
                sidebar.classList.contains("open") &&
                !sidebar.contains(event.target) &&
                !sidebarToggle.contains(event.target)
            ) {
                sidebar.classList.remove("open");
            }
        });
    }

    // ==========================================
    // 9. XÁC NHẬN CÁC FORM XÓA
    // ==========================================
    document.querySelectorAll("form[data-confirm]").forEach(form => {
        form.addEventListener("submit", function (event) {
            const message = form.dataset.confirm;

            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

});