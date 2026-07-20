const rootElement = document.getElementById('react-root');
const torneoId = rootElement.getAttribute('data-torneo-id');

function ClassificaApp() {
    const [data, setData] = React.useState([]);

    React.useEffect(() => {
        fetch(`/api/tornei/${torneoId}/classifica-data`)
            .then(res => res.json())
            .then(json => setData(json));        ///data
    }, []);

    // Logica per colorare solo la prima (verde) e l'ultima (rossa)
    const getRowStyle = (index, total) => {
        let color = '#333';
        let fontWeight = 'normal';

        if (index === 0) { 
            color = '#27ae60'; // Verde per la prima
            fontWeight = 'bold';
        } else if (index === total - 1) { 
            color = '#e74c3c'; // Rosso per l'ultima
        }

        return {
            backgroundColor: '#fff',
            borderBottom: 'px solid #eee',
            transition: '0.3s',
            fontWeight: fontWeight,
            color: color
        };
    };

    return (
        // Contenitore centrato con larghezza massima limitata
        <div style={{ maxWidth: '800px', margin: '40px auto', padding: '20px', borderRadius: '12px', boxShadow: '0 4px 15px rgba(0,0,0,0.1)' }}>
            <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: '0 8px' }}>
                <thead>
                    <tr style={{ backgroundColor: '#2c3e50', color: '#fff' }}>
                        <th style={{ padding: '15px', borderRadius: '8px 0 0 8px', textAlign: 'left' }}>Squadra</th>
                        <th style={{ padding: '15px' }}>G</th>
                        <th style={{ padding: '15px' }}>V</th>
                        <th style={{ padding: '15px' }}>N</th>
                        <th style={{ padding: '15px' }}>P</th>
                        <th style={{ padding: '15px' }}>DR</th>
                        <th style={{ padding: '15px', borderRadius: '0 8px 8px 0' }}>Punti</th>
                    </tr>
                </thead>
                <tbody>
                    {data.map((row, index) => (
                        <tr key={index} style={getRowStyle(index, data.length)}>
                            <td style={{ padding: '15px' }}>{row.nomeSquadra}</td>
                            <td style={{ padding: '15px' }}>{row.giocate}</td>
                            <td style={{ padding: '15px' }}>{row.vinte}</td>
                            <td style={{ padding: '15px' }}>{row.pareggiate}</td>
                            <td style={{ padding: '15px' }}>{row.perse}</td>
                            <td style={{ padding: '15px' }}>{row.golFatti - row.golSubiti}</td>
                            <td style={{ padding: '15px', borderRadius: '0 8px 8px 0' }}>
                               <span style={{ background: '#ecf0f1', padding: '5px 10px', borderRadius: '4px' }}>
                                 {row.punti}
                               </span>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}

const root = ReactDOM.createRoot(rootElement);
root.render(<ClassificaApp />);