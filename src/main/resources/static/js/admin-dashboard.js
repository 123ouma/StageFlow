
document.addEventListener("DOMContentLoaded", () => {

    const stagesCanvas =
        document.getElementById("stagesChart");

    const statusCanvas =
        document.getElementById("statusChart");

    const periodSelect =
        document.getElementById("chartPeriod");

    const dashboardData =
        document.getElementById("dashboardData");

    if (!stagesCanvas || !statusCanvas
        || !dashboardData || !window.Chart) {
        return;
    }

    // DONNEES REELLES DU BACKEND

    const months =
        dashboardData.dataset.months.split("|");

    const debuts =
        dashboardData.dataset.debuts
            .split(",").map(Number);

    const fins =
        dashboardData.dataset.fins
            .split(",").map(Number);

    const statusValues = [

        Number(dashboardData.dataset.enCours || 0),

        Number(dashboardData.dataset.termines || 0),

        Number(dashboardData.dataset.planifies || 0),

        Number(dashboardData.dataset.annules || 0)

    ];

    const total = statusValues.reduce(
        (sum, value) => sum + value, 0);

    function getColor(variable) {

        return getComputedStyle(document.documentElement)
            .getPropertyValue(variable)
            .trim();
    }

    Chart.defaults.font.family =
        "'Plus Jakarta Sans', sans-serif";

    Chart.defaults.font.size = 11;

    const animationDuration = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    ).matches ? 0 : 700;

    // GRAPHIQUE MENSUEL

    const stagesChart = new Chart(stagesCanvas, {

        type: "bar",

        data: {

            labels: months,

            datasets: [

                {
                    label: "Débuts prévus",
                    data: debuts,
                    backgroundColor: "#7654d8",
                    borderRadius: 6,
                    borderSkipped: false,
                    maxBarThickness: 26
                },

                {
                    label: "Stages terminés (fin prévue)",
                    data: fins,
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
                duration: animationDuration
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

                    suggestedMax: 1,

                    border: {
                        display: false
                    },

                    grid: {
                        color: getColor("--border")
                    },

                    ticks: {
                        color: getColor("--muted"),
                        precision: 0
                    }

                }

            }

        }

    });

    // GRAPHIQUE DES STATUTS

    const statusChart = new Chart(statusCanvas, {

        type: "doughnut",

        data: {

            labels: total === 0
                ? ["Aucun stage"]
                : [
                    "En cours",
                    "Terminés",
                    "Planifiés",
                    "Annulés"
                ],

            datasets: [{

                data: total === 0
                    ? [1]
                    : statusValues,

                backgroundColor: total === 0
                    ? [getColor("--border")]
                    : [
                        "#7654d8",
                        "#10b981",
                        "#f59e0b",
                        "#ef4444"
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
                duration: animationDuration
            },

            plugins: {

                legend: {
                    display: false
                },

                tooltip: {
                    enabled: total > 0
                }

            }

        }

    });

    // FILTRE PAR PERIODE

    periodSelect?.addEventListener("change", () => {

        const count =
            Number(periodSelect.value) === 3 ? 3 : 6;

        stagesChart.data.labels =
            months.slice(-count);

        stagesChart.data.datasets[0].data =
            debuts.slice(-count);

        stagesChart.data.datasets[1].data =
            fins.slice(-count);

        stagesChart.update();

    });

    // DARK MODE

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

        if (total === 0) {

            statusChart.data.datasets[0].backgroundColor =
                [border];

        }

        stagesChart.update("none");

        statusChart.update("none");

    });

    themeObserver.observe(document.documentElement, {

        attributes: true,

        attributeFilter: ["data-theme"]

    });

});
window.addEventListener("load", () => {
    if (window.lucide) {
        window.lucide.createIcons();
    }
});
