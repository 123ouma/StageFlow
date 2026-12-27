
document.addEventListener("DOMContentLoaded", () => {

    const stagesCanvas =
        document.getElementById("stagesChart");

    const statusCanvas =
        document.getElementById("statusChart");

    const periodSelect =
        document.getElementById("chartPeriod");

    if (!stagesCanvas || !statusCanvas || !window.Chart) {
        return;
    }

    // DONNEES TEMPORAIRES DE DEMONSTRATION

    const months = [
        "Juil.", "Août", "Sept.",
        "Oct.", "Nov.", "Déc."
    ];

    const assigned = [12, 18, 24, 20, 28, 26];
    const completed = [5, 8, 10, 12, 16, 24];

    function getColor(variable) {
        return getComputedStyle(document.documentElement)
            .getPropertyValue(variable)
            .trim();
    }

    Chart.defaults.font.family =
        "'Plus Jakarta Sans', sans-serif";

    Chart.defaults.font.size = 11;

    // BAR CHART

    const stagesChart = new Chart(stagesCanvas, {

        type: "bar",

        data: {
            labels: months,
            datasets: [
                {
                    label: "Stages affectés",
                    data: assigned,
                    backgroundColor: "#7654d8",
                    borderRadius: 6,
                    borderSkipped: false,
                    maxBarThickness: 26
                },
                {
                    label: "Stages terminés",
                    data: completed,
                    backgroundColor: "#c4b5fd",
                    borderRadius: 6,
                    borderSkipped: false,
                    maxBarThickness: 26
                }
            ]
        },

        options: {

            responsive: true,
            maintainAspectRatio: false,

            interaction: {
                mode: "index",
                intersect: false
            },

            animation: {
                duration: window.matchMedia(
                    "(prefers-reduced-motion: reduce)"
                ).matches ? 0 : 700
            },

            plugins: {
                legend: {
                    position: "bottom",
                    labels: {
                        color: getColor("--muted"),
                        usePointStyle: true,
                        pointStyle: "circle",
                        padding: 20
                    }
                }
            },

            scales: {

                x: {
                    grid: {
                        display: false
                    },
                    border: {
                        display: false
                    },
                    ticks: {
                        color: getColor("--muted")
                    }
                },

                y: {
                    beginAtZero: true,
                    border: {
                        display: false
                    },
                    grid: {
                        color: getColor("--border")
                    },
                    ticks: {
                        color: getColor("--muted"),
                        stepSize: 10
                    }
                }

            }

        }

    });

    // DOUGHNUT CHART

    const statusChart = new Chart(statusCanvas, {

        type: "doughnut",

        data: {

            labels: [
                "En cours",
                "Terminés",
                "En attente"
            ],

            datasets: [{
                data: [96, 24, 8],
                backgroundColor: [
                    "#7654d8",
                    "#10b981",
                    "#f59e0b"
                ],
                borderColor: getColor("--surface"),
                borderWidth: 4,
                borderRadius: 5,
                hoverOffset: 5
            }]

        },

        options: {

            responsive: true,
            maintainAspectRatio: false,
            cutout: "78%",

            animation: {
                duration: window.matchMedia(
                    "(prefers-reduced-motion: reduce)"
                ).matches ? 0 : 700
            },

            plugins: {
                legend: {
                    display: false
                }
            }

        }

    });

    // PERIOD FILTER

    periodSelect?.addEventListener("change", () => {

        const count = Number(periodSelect.value);

        stagesChart.data.labels =
            months.slice(-count);

        stagesChart.data.datasets[0].data =
            assigned.slice(-count);

        stagesChart.data.datasets[1].data =
            completed.slice(-count);

        stagesChart.update();

    });

    // DARK MODE SUPPORT

    const themeObserver = new MutationObserver(() => {

        const muted = getColor("--muted");
        const border = getColor("--border");

        stagesChart.options.scales.x.ticks.color = muted;
        stagesChart.options.scales.y.ticks.color = muted;
        stagesChart.options.scales.y.grid.color = border;

        stagesChart.options.plugins.legend.labels.color =
            muted;

        statusChart.data.datasets[0].borderColor =
            getColor("--surface");

        stagesChart.update("none");
        statusChart.update("none");

    });

    themeObserver.observe(document.documentElement, {
        attributes: true,
        attributeFilter: ["data-theme"]
    });

});
