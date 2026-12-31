
document.addEventListener("DOMContentLoaded", () => {

    const canvas =
        document.getElementById("teacherStatusChart");

    if (!canvas || !window.Chart) {
        return;
    }

    const values = [
        Number(canvas.dataset.planifies || 0),
        Number(canvas.dataset.encours || 0),
        Number(canvas.dataset.termines || 0),
        Number(canvas.dataset.annules || 0)
    ];

    const total = values.reduce((a, b) => a + b, 0);
    const empty = total === 0;

    function getColor(variable) {

        return getComputedStyle(document.documentElement)
            .getPropertyValue(variable).trim();
    }

    const chart = new Chart(canvas, {

        type: "doughnut",

        data: {

            labels: empty
                ? ["Aucun stage"]
                : [
                    "Planifiés",
                    "En cours",
                    "Terminés",
                    "Annulés"
                ],

            datasets: [{

                data: empty ? [1] : values,

                backgroundColor: empty
                    ? [getColor("--border")]
                    : [
                        "#f59e0b",
                        "#7654d8",
                        "#10b981",
                        "#ef4444"
                    ],

                borderColor: getColor("--surface"),
                borderWidth: 4,
                borderRadius: 5,
                hoverOffset: empty ? 0 : 5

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
                },

                tooltip: {
                    enabled: !empty
                }

            }

        }

    });

    const observer = new MutationObserver(() => {

        chart.data.datasets[0].borderColor =
            getColor("--surface");

        if (empty) {

            chart.data.datasets[0].backgroundColor =
                [getColor("--border")];
        }

        chart.update("none");

    });

    observer.observe(document.documentElement, {
        attributes: true,
        attributeFilter: ["data-theme"]
    });

});
