

// Call the dataTables jQuery plugin
var firestore = firebase.firestore();
var database = firebase.database();
const messaging = firebase.messaging();

var tableData = document.getElementById('tableData');
var OptionFilter = 'USERS';
var paginationindex = 0;
var tempcollection = [];
var originalcollection = [];
var pagestatus = 0;
var lastVisible = null;// Base query
var lastVisibleSheti = null;// Base query
// Base query
var UsersQuery = firebase.firestore().collection("Userinfo").orderBy("date", "desc");



function getAllUsers() {

    paginationindex = 0;
    tempcollection = [];
    originalcollection = [];
    pagestatus = 0;
    lastVisible = null;
    $("#tableData").html('');
    // showLoading();
    UsersQuery.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.docs.length - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                id: doc.id,
                ...doc.data()
            });
        });
    }).then(() => {
        originalcollection[pagestatus] = tempcollection;
        // hideLoading();
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length <= 0) {
            document.getElementById('UserListTable').style.display = "none";
            document.getElementById('NoProduct').style.display = "flex";
            document.getElementById('previous').classList.add('d-none');
            document.getElementById('next').classList.add('d-none');
        } else {
            document.getElementById('UserListTable').style.display = "block";
            document.getElementById('NoProduct').style.display = "none";
            document.getElementById('previous').classList.remove('d-none');
            document.getElementById('next').classList.remove('d-none');
        }
    })
}
getAllUsers();



var NextBt = document.getElementById("next");
var PrevBt = document.getElementById("previous");

async function nextPage() {
    tempcollection = [];
    showLoading();
    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        if (OptionFilter === "SHETI" || FILTERS['cropMainCat'] || FILTERS['crop']) {
            try {
                console.log(FILTERS['cropMainCat']);
                const shetiQuerySnapshot = await FIREBASESHETI.startAfter(lastVisibleSheti).limit(10).get();
                lastVisibleSheti = shetiQuerySnapshot.docs[shetiQuerySnapshot.docs.length - 1];

                for (const sheti of shetiQuerySnapshot.docs) {
                    const userQuerySnapshot = await UsersQuery.where('userID', '==', sheti.data().userId).get();
                    lastVisible = userQuerySnapshot.docs[userQuerySnapshot.docs.length - 1];

                    userQuerySnapshot.forEach((doc) => {
                        tempcollection.push({
                            id: doc.id,
                            crop: sheti.data().crop,
                            cropMainCat: sheti.data().cropMainCat,
                            ...doc.data()
                        });
                    });
                }

                document.getElementById('categoryPika').classList.remove('d-none');
                document.getElementById('categoryCrop').classList.remove('d-none');

                originalcollection[pagestatus] = tempcollection;
                hideLoading();
                renderTable(originalcollection, pagestatus);
            } catch (error) {
                console.error('Error fetching next page data:', error);
            }


        } else {
            try {
                const querySnapshot = await UsersQuery.startAfter(lastVisible).limit(10).get();
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data available");
                } else {
                    tableData.innerHTML = '';
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];

                    querySnapshot.forEach((doc) => {
                        tempcollection.push({
                            id: doc.id,
                            ...doc.data()
                        });
                    });

                }

                document.getElementById('categoryPika').classList.add('d-none');
                document.getElementById('categoryCrop').classList.add('d-none');
                originalcollection[pagestatus] = tempcollection;
                hideLoading();
                renderTable(originalcollection, pagestatus);
            } catch (error) {
                console.error('Error fetching next page data:', error);
            }
        }
    } else {
        if (originalcollection.length - 1 !== pagestatus) {
            tableData.innerHTML = '';
            hideLoading();
            renderTable(originalcollection, pagestatus + 1);
            pagestatus++;
            NextBt.disabled = false;
        } else {
            NextBt.disabled = true;
            swal("There is no data available");
        }
    }
    PrevBt.disabled = false;
}


function previousPage() {
    showLoading();
    NextBt.disabled = false;
    if (pagestatus > 0) {
        tableData.innerHTML = '';
        pagestatus--;
        hideLoading();
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }

};



var FILTERS = {
    userType: '',
    district: '',
    tahsil: '',
    village: '',
    keywords: '',
    cropMainCat: '',
    crop: '',
    startDate: '',
    endDate: '',
};


$(function () {
    $('#datepicker_from').datepicker({ format: 'dd/mm/yyyy' })
    $('#datepicker_to').datepicker({ format: 'dd/mm/yyyy' })
});

var datepicker_from = document.getElementById('datepicker_from');
var datepicker_to = document.getElementById('datepicker_to');
var dropdown_coins = document.getElementById('dropdown_coins');
var District_Drop_Down = document.getElementById('District_Drop_Down');
var Tahasil = document.getElementById('Tahasil');
var village = document.getElementById('village');
var User_Peka_filter = document.getElementById('User_Peka_filter');
var User_Peka_Sub_filter = document.getElementById('User_Peka_Sub_filter');
var User_Proffesion = document.getElementById('User_Proffesion');

function OpenFilter(params) {
    $('#FilterModal').modal();
}

var proffesionMenu = ["शेतकरी", "शेतमाल व्यापारी", "शेती निगडीत व्यवसाय", "थेट ग्राहक (नोकरदार वगैरे)"];
var Vibhag_List = [];
var District_List = [];
var Tahsil_List = [];
var Village_List = [];
var Category_List = [];
var SubCategory_List = [];

var Selected_Vibhag = '';
var Selected_District = '';
var Selected_Taluka = '';
var Selected_Village = '';
var Selected_Category = '';
var Selected_Crop = '';
var Selected_Prof = '';




var RenderDistricts = firebase.firestore().collection("SaatBara");


$('#datepicker_from').on('change', function () {
    FILTERS.startDate = $(this)[0].value;
});

$('#datepicker_to').on('change', function () {
    FILTERS.endDate = $(this)[0].value;
});


(() => {

    const proff = []
    proffesionMenu.forEach((data) => {
        proff.push(`<input type="button" class="dropdown-item" type="button" value="${data}"/>`)
    })
    $('#Profession_menuItems').append(proff.join(""))
    $('#Profession_menuItems').on('click', '.dropdown-item', function (e) {
        document.getElementById('User_Proffesion').innerText = `${e.target.value}`;
        $("#User_Proffesion").dropdown('toggle');
        Selected_Prof = e.target.value;
        FILTERS.userType = e.target.value;
    })
    $('#searchCoin6').on('input', function (e) {
        const searchTerm = e.target.value;
        const filteredUserTypes = proffesionMenu.filter((type) =>
            type.includes(searchTerm)
        );
        const filteredContents = filteredUserTypes.map(
            (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
        );
        $('#Profession_menuItems').html(filteredContents.join(''));
    });

})()

RenderVibhag();

function RenderVibhag() {

    firebase.firestore().collection("SaatBara").orderBy('no', 'asc').get().then((querySnapshot) => {
        return querySnapshot.docs.map((doc) => {
            return {
                id: doc.id,
                name: doc.data().name
            }
        });
    }).then((Vibhag_List) => {
        const vibhags = []
        Vibhag_List.forEach((data) => {
            vibhags.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems').html(vibhags.join(""))
        $('#menuItems').on('click', '.dropdown-item', function (e) {
            document.getElementById('dropdown_coins').innerText = `${e.target.value}`;
            document.getElementById('District_Drop_Down').disabled = false;
            $("#dropdown_coins").dropdown('toggle');
            Selected_Vibhag = e.target.id;
            document.getElementById('Tahasil').disabled = true;
            FILTERS.district = '';
            FILTERS.tahsil = '';
            document.getElementById('village').disabled = true;
            FILTERS.village = '';
            document.getElementById('village').innerText = `गाव`;
            document.getElementById('District_Drop_Down').innerText = `जिल्हा`;
            Districts_(Selected_Vibhag);
        })
        $('#searchCoin').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = Vibhag_List.filter((type) =>
                type.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#menuItems').html(filteredContents.join(''));
        });
    })


}

function Districts_(vibhag) {

    if (vibhag) {
        console.log(vibhag, Selected_Vibhag)
        firebase.firestore().collection("SaatBara").doc(vibhag).collection('District').get().then((querySnapshot) => {
            return querySnapshot.docs.map((doc) => {
                return {
                    id: doc.id,
                    name: doc.data().name
                }
            })
        }).then((District_List) => {
            const districts = []
            District_List.forEach((data) => {
                districts.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-dist').html(districts.join(""))
            $('#menuItems-dist').on('click', '.dropdown-item', function (e) {
                document.getElementById('District_Drop_Down').innerText = `${e.target.value}`;
                document.getElementById('Tahasil').disabled = false;
                $("#dropdown_coins").dropdown('toggle');

                document.getElementById('village').disabled = true;
                FILTERS.tahsil = '';
                document.getElementById('Tahasil').innerText = `तालुका`;
                FILTERS.district = e.target.value;;
                Selected_District = e.target.id;
                Talukas_(Selected_District);

            })
            $('#searchCoin1').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = District_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-dist').html(filteredContents.join(''));
            });
        })
    }

}

function Talukas_(district) {
    if (district) {
        console.log(district, Selected_Vibhag, Selected_District)
        firebase.firestore().collection("SaatBara").doc(Selected_Vibhag).collection('District').doc(Selected_District).collection('Talukas').get().then((querySnapshot) => {
            return querySnapshot.docs.map((doc) => {
                return {
                    id: doc.id,
                    name: doc.data().dtname
                }
            })
        }).then((Tahsil_List) => {
            console.log(Tahsil_List)
            const talukas = []
            Tahsil_List.forEach((data) => {
                talukas.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-Taluka').html(talukas.join(""))
            $('#menuItems-Taluka').on('click', '.dropdown-item', function (e) {
                document.getElementById('Tahasil').innerText = `${e.target.value}`;
                document.getElementById('village').disabled = false;
                $("#Tahasil").dropdown('toggle');
                FILTERS.village = '';
                document.getElementById('village').innerText = `गाव`;
                FILTERS.tahsil = e.target.value;
                Selected_Taluka = e.target.id;
                Villages_(Selected_Taluka);

            })
            $('#searchCoin2').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = Tahsil_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-Taluka').html(filteredContents.join(''));
            });
        })
    }
}

function Villages_(taluka) {
    if (taluka) {
        console.log(taluka, Selected_Taluka)
        firebase.firestore().collection("SaatBara").doc(Selected_Vibhag).collection('District').doc(Selected_District).collection('Talukas').doc(taluka).collection('Villages').get().then((querySnapshot) => {
            return querySnapshot.docs.map((doc) => {
                return {
                    id: doc.id,
                    name: doc.data().village_name
                }
            })
        }).then((Village_List) => {
            console.log(Village_List)
            const village = []
            Village_List.forEach((data) => {
                village.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
            })
            $('#menuItems-village').html(village.join(""))
            $('#menuItems-village').on('click', '.dropdown-item', function (e) {
                document.getElementById('village').innerText = `${e.target.value}`;
                $("#village").dropdown('toggle');
                FILTERS.village = e.target.value;
                Selected_Village = e.target.id;
            })
            $('#searchCoin3').on('input', function (e) {
                const searchTerm = e.target.value;
                const filteredUserTypes = Village_List.filter((type) =>
                    type.includes(searchTerm)
                );
                const filteredContents = filteredUserTypes.map(
                    (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
                );
                $('#menuItems-village').html(filteredContents.join(''));
            });
        })
    }
}

renderCategory()
function renderCategory() {
    firebase.firestore().collection('ShetiPik').orderBy('catSno', 'asc').get().then((querySnapshot) => {
        return querySnapshot.docs.map((doc) => {
            return {
                id: doc.id,
                name: doc.data().mainCatName
            }
        })
    }).then((Category_List) => {

        const categories = []
        Category_List.forEach((data) => {
            categories.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems-MainCatgory').html(categories.join(""))
        $('#menuItems-MainCatgory').on('click', '.dropdown-item', function (e) {
            document.getElementById('User_Peka_filter').innerText = `${e.target.value}`;
            document.getElementById('User_Peka_Sub_filter').disabled = false;
            $("#User_Peka_filter").dropdown('toggle');
            FILTERS.cropMainCat = e.target.value;
            document.getElementById('User_Peka_Sub_filter').innerText = `पीक`;
            FILTERS.crop = '';
            Selected_Category = e.target.id;
            renerSubCatDetails(Selected_Category);
        })
        $('#searchCoin4').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = Category_List.filter((type) =>
                type.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#menuItems-MainCatgory').html(filteredContents.join(''));
        });
    })
}

function renerSubCatDetails(category) {
    console.log(category)
    firebase.firestore().collection('ShetiPik').doc(category).collection('SubCat').orderBy('sno', 'asc').get().then((querySnapshot) => {
        return querySnapshot.docs.map((doc) => {
            return {
                id: doc.id,
                name: doc.data().pikName
            }
        })
    }).then((SubCategory_List) => {

        const subcat = []
        SubCategory_List.forEach((data) => {
            subcat.push(`<input type="button" class="dropdown-item" id="${data.id}" type="button" value="${data.name}"/>`)
        })
        $('#menuItems-pika').html(subcat.join(""))
        $('#menuItems-pika').on('click', '.dropdown-item', function (e) {
            document.getElementById('User_Peka_Sub_filter').innerText = `${e.target.value}`;

            $("#User_Peka_Sub_filter").dropdown('toggle');
            FILTERS.crop = e.target.value;
            Selected_Crop = e.target.id;
        })
        $('#searchCoin5').on('input', function (e) {
            const searchTerm = e.target.value;
            const filteredUserTypes = SubCategory_List.filter((type) =>
                type.includes(searchTerm)
            );
            const filteredContents = filteredUserTypes.map(
                (data) => `<input type="button" class="dropdown-item" type="button" value="${data}"/>`
            );
            $('#menuItems-pika').html(filteredContents.join(''));
        });
    })
}





var FIREBASESHETI = firebase.firestore().collection('Sheti').orderBy('date', 'desc');

function ApplyFilter() {

    UsersQuery = firebase.firestore().collection("Userinfo").orderBy('date', 'desc');

    document.getElementById('ResetFilterInModal').style.display = 'block';
    $("#scroll-filter-tags").html('');

    Object.keys(FILTERS).forEach((key) => {
        if (FILTERS[key] && FILTERS[key].trim() !== '') {
            // console.log(FILTERS[key], key);
            if (OptionFilter === "SHETI") {
                console.log(OptionFilter);
                if (['cropMainCat', 'crop'].includes(key)) {
                    FIREBASESHETI = FIREBASESHETI.where(key, '==', FILTERS[key]);
                } else if (['startDate', 'endDate'].includes(key)) {
                    const dateStr = FILTERS[key];
                    if (moment(dateStr, 'DD/MM/YYYY').isValid()) {
                        const timestamp = firebase.firestore.Timestamp.fromDate(moment(dateStr, 'DD/MM/YYYY').toDate());
                        UsersQuery = UsersQuery.where('date', key === 'startDate' ? '>=' : '<=', timestamp);
                    }
                } else if (key === 'cropMainCat' && ['district', 'tahsil', 'village'].includes(key)) {
                    FIREBASESHETI = FIREBASESHETI.where(key, '==', FILTERS[key]);
                } else {
                    UsersQuery = UsersQuery.where(key, '==', FILTERS[key]);
                }
            } else {
                console.log(OptionFilter);
                if (['startDate', 'endDate'].includes(key)) {
                    const dateStr = FILTERS[key];
                    if (moment(dateStr, 'DD/MM/YYYY').isValid()) {
                        const timestamp = firebase.firestore.Timestamp.fromDate(moment(dateStr, 'DD/MM/YYYY').toDate());
                        UsersQuery = UsersQuery.where('date', key === 'startDate' ? '>=' : '<=', timestamp);
                    }
                } else if (key === 'keywords') {
                    console.log(key);
                    UsersQuery = UsersQuery.where("keywords", "array-contains", FILTERS[key]);
                } else {
                    UsersQuery = UsersQuery.where(key, '==', FILTERS[key]);
                }
            }

            // if (key === 'keywords') {
            //     UsersQuery = UsersQuery.where("keywords", "array-contains", FILTERS[key]);
            // } else if (['cropMainCat', 'crop'].includes(key)) {
            //     FIREBASESHETI = FIREBASESHETI.where(key, '==', FILTERS[key]);
            // } else if (['startDate', 'endDate'].includes(key)) {
            //     const dateStr = FILTERS[key];
            //     if (moment(dateStr, 'DD/MM/YYYY').isValid()) {
            //         const timestamp = firebase.firestore.Timestamp.fromDate(moment(dateStr, 'DD/MM/YYYY').toDate());
            //         UsersQuery = UsersQuery.where('date', key === 'startDate' ? '>=' : '<=', timestamp);
            //     }
            // } else if (key === 'cropMainCat' && ['district', 'tahsil', 'village'].includes(key)) {

            //     FIREBASESHETI = FIREBASESHETI.where(key, '==', FILTERS[key]);
            // } else {
            //     // console.log(key)
            //     UsersQuery = UsersQuery.where(key, '==', FILTERS[key]);
            // }

            // Append filter tags if needed
            $("#scroll-filter-tags").append(`
                <div class="btn-group m-1" role="group" id="KEY-${key}">
                    <button type="button" class="btn btn-success btn-sm border-0 shadow-sm">${key}</button>
                    <button type="button" class="btn btn-danger btn-sm border-0 shadow-sm" onclick="clickRemoveFilter('${key}')">
                        <i class="fa-solid fa-xmark fa-sm p-1"></i>
                    </button>
                </div>
            `);
        }
    });

    handleToFilter();
}


const filterButtons = document.querySelectorAll('.filtermodal button');

filterButtons.forEach(button => {
    button.addEventListener('click', async (e) => {
        const selectedOption = e.target.dataset.filteroption;

        // Step 1: Update active button styles
        filterButtons.forEach(btn => {
            btn.classList.remove('btn-info');
            btn.classList.add('btn-outline-info');
        });
        button.classList.remove('btn-outline-info');
        button.classList.add('btn-info');

        // Step 2: Toggle filters based on selected option
        const show = (selector) => $(selector).removeClass("d-none");
        const hide = (selector) => $(selector).addClass("d-none");

        if (selectedOption === "Users") {
            show(".filter-datewise");
            show(".filter-locations");
            hide(".filter-sheticategory");
            show(".filter-type");
        } else if (selectedOption === "Sheti") {
            hide(".filter-datewise");
            show(".filter-locations");
            show(".filter-sheticategory");
            hide(".filter-type");
        }
        clearAllFilters();
        OptionFilter = selectedOption.toUpperCase();
        await handleToFilter();
        // Step 3: Log selected option (optional)
        console.log("Selected Filter Option:", selectedOption);
    });
});


function clearAllFilters() {
    ResetFilter();
    // ["startDate", "endDate", "district", "tahsil", "cropMainCat", "userType", "crop", "village"].forEach((key) => {
    //     clickRemoveFilter(key);
    // })
}

function showLoading() {
    document.getElementById('loadingPopup').classList.remove('d-none');
}

function hideLoading() {
    document.getElementById('loadingPopup').classList.add('d-none');
}


function clickRemoveFilter(key) {

    var datepicker_from = document.getElementById('datepicker_from');
    var datepicker_to = document.getElementById('datepicker_to');
    var dropdown_coins = document.getElementById('dropdown_coins');
    var District_Drop_Down = document.getElementById('District_Drop_Down');
    var Tahasil = document.getElementById('Tahasil');
    var village = document.getElementById('village');
    var User_Peka_filter = document.getElementById('User_Peka_filter');
    var User_Peka_Sub_filter = document.getElementById('User_Peka_Sub_filter');
    var User_Proffesion = document.getElementById('User_Proffesion');


    const dependencies = {
        'startDate': ['startDate', 'endDate'],
        'endDate': ['startDate', 'endDate'],
        'district': ['district', 'tahsil', 'village'],
        'tahsil': ['tahsil', 'village'],
        'cropMainCat': ['cropMainCat', 'crop']
    };

    (dependencies[key] || [key]).forEach((k) => {
        if (k === 'keywords') {
            document.getElementById('searchUserValue').value = '';
        }
        const element = document.getElementById(`KEY-${k}`);
        if (element) {
            element.remove();
        }

        if (k == 'startDate' || k == "endDate") {
            datepicker_from.value = '';
            datepicker_to.value = '';
        }
        if (k == 'cropMainCat') {
            User_Peka_filter.innerText = 'पीक Category';
            User_Peka_Sub_filter.innerText = 'पीक';
            User_Peka_Sub_filter.disabled = true;
        }
        if (k === 'crop') {
            User_Peka_Sub_filter.innerText = 'पीक';
        }

        if (k === 'district') {
            District_Drop_Down.innerText = 'जिल्हा';
            Tahasil.innerText = 'तालुका';
            Tahasil.disabled = true;
            village.innerText = 'गाव';
            village.disabled = true;
        }
        if (k === 'tahsil') {
            Tahasil.innerText = 'तालुका';
            village.innerText = 'गाव';
            village.disabled = true;
        }
        if (k === 'village') {
            village.innerText = 'गाव';
        }

        if (k === 'userType') {
            User_Proffesion.innerText = 'Proffesion';
        }

        FILTERS[k] = '';
    });

    ApplyFilter();
}

async function handleToFilter() {
    try {
        paginationindex = 0;
        tempcollection = [];
        originalcollection = [];
        pagestatus = 0;
        lastVisible = null;
        $("#tableData").html('');
        showLoading();
            console.log(OptionFilter)
        if (OptionFilter === "SHETI" || FILTERS['cropMainCat'] || FILTERS['crop']) {
            // const sheticount = await FIREBASESHETI.get();
            // console.log(sheticount.size);
            const shetiQuerySnapshot = await FIREBASESHETI.limit(10).get();
            lastVisibleSheti = shetiQuerySnapshot.docs[shetiQuerySnapshot.docs.length - 1];
            console.log(shetiQuerySnapshot.size);
            for (const sheti of shetiQuerySnapshot.docs) {
                const userQuerySnapshot = await UsersQuery.where('userID', '==', sheti.data().userId).get();
                lastVisible = userQuerySnapshot.docs[userQuerySnapshot.docs.length - 1];
                tempcollection = [];
                userQuerySnapshot.forEach((doc) => {
                    tempcollection.push({
                        id: doc.id,
                        crop: sheti.data().crop,
                        cropMainCat: sheti.data().cropMainCat,
                        ...doc.data()
                    });
                });
            }
            document.getElementById('categoryPika').classList.remove('d-none');
            document.getElementById('categoryCrop').classList.remove('d-none');
            originalcollection = [tempcollection];
            hideLoading();
            renderTable(originalcollection, pagestatus);
        } else {
            // const sheticount = await UsersQuery.get();
            // console.log(sheticount.size);
            const userQuerySnapshot = await UsersQuery.limit(10).get();
            lastVisible = userQuerySnapshot.docs[userQuerySnapshot.docs.length - 1];
            tempcollection = [];
            userQuerySnapshot.forEach((doc) => {
                tempcollection.push({
                    id: doc.id,
                    ...doc.data()
                });
            });

            originalcollection = [tempcollection];
            hideLoading();
            renderTable(originalcollection, pagestatus);
            document.getElementById('categoryPika').classList.add('d-none');
            document.getElementById('categoryCrop').classList.add('d-none');
        }

        renderTableBasedOnCollectionLength(originalcollection);

    } catch (error) {
        console.error('Error:', error);
    }
}

function renderTableBasedOnCollectionLength(collection) {
    if (collection.length <= 0) {
        hideTableAndShowNoProduct();
    } else {
        showTableAndHideNoProduct();
    }
}

function hideTableAndShowNoProduct() {
    document.getElementById('UserListTable').style.display = "none";
    document.getElementById('NoProduct').style.display = "flex";
    document.getElementById('previous').classList.add('d-none');
    document.getElementById('next').classList.add('d-none');
}

function showTableAndHideNoProduct() {
    document.getElementById('UserListTable').style.display = "block";
    document.getElementById('NoProduct').style.display = "none";
    document.getElementById('previous').classList.remove('d-none');
    document.getElementById('next').classList.remove('d-none');
}

function renderTable(originalcollection, currentPage) {
    console.log(originalcollection, currentPage);
    $("#tableData").html('');

    originalcollection[currentPage].forEach((data) => {
        if (OptionFilter === "SHETI" || data.crop || data.cropMainCat) {
            $("#tableData").append(`
                <tr id="${data.id}" onclick="showprofile(this.id)">
                    <th style="cursor:pointer"><a id="${data.id}" onclick="showprofile(this.id)">${moment(data.date.toDate()).format("DD/MM/YYYY")}</a> </th>
                    <th>${data.userName}</th>
                    <th>${data.userType}</th>
                    <th>${data.cropMainCat}</th>
                    <th>${data.crop}</th>
                    <th>${data.district}</th>
                    <th>${data.tahsil}</th>
                    <th>${data.village}</th>
                    <th>${data.userContact}</th>
                </tr>
            `);
        } else {
            document.getElementById('categoryPika').classList.add('d-none');
            document.getElementById('categoryCrop').classList.add('d-none');
            $("#tableData").append(`
                <tr id="${data.id}" onclick="showprofile(this.id)">
                    <th style="cursor:pointer"><a id="${data.id}" onclick="showprofile(this.id)">${moment(data.date.toDate()).format("DD/MM/YYYY")}</a> </th>
                    <th>${data.userName}</th>
                    <th>${data.userType}</th>
                    <th>${data.district}</th>
                    <th>${data.tahsil}</th>
                    <th>${data.village}</th>
                    <th>${data.userContact}</th>
                </tr>
            `);
        }
    });
}


function handleUIDisplay() {
    console.log(originalcollection);

}



$("#searchUserValue").on("keyup", function (event) {
    if (event.keyCode === 13) {
        searchFilterUser()
    }
})

function ResetFilterSearch(value) {
    FILTERS.keywords = value.toLowerCase();
    ApplyFilter()

}

function searchFilterUser() {

    var inputValue = document.getElementById("searchUserValue"); // input field from html file
    originalcollection = []
    tempcollection = [];
    FILTERS.keywords = inputValue.value.toLowerCase();
    ApplyFilter()
}

function ResetFilter() {
    var datepicker_from = document.getElementById('datepicker_from');
    var datepicker_to = document.getElementById('datepicker_to');
    var dropdown_coins = document.getElementById('dropdown_coins');
    var District_Drop_Down = document.getElementById('District_Drop_Down');
    var Tahasil = document.getElementById('Tahasil');
    var village = document.getElementById('village');
    var User_Peka_filter = document.getElementById('User_Peka_filter');
    var User_Peka_Sub_filter = document.getElementById('User_Peka_Sub_filter');
    var User_Proffesion = document.getElementById('User_Proffesion');
    document.getElementById("searchUserValue").value = '';
    datepicker_from.value = '';
    datepicker_to.value = '';
    dropdown_coins.innerText = 'विभाग';
    District_Drop_Down.innerText = 'जिल्हा';
    Tahasil.innerText = 'तालुका';
    village.innerText = 'गाव';
    User_Peka_filter.innerText = 'पीक Category';
    User_Peka_Sub_filter.innerText = 'पीक';
    User_Proffesion.innerText = 'Proffesion';
    $("#scroll-filter-tags").html('');
    $("#FilterModal").modal('hide');
    FILTERS = {
        userType: '',
        district: '',
        tahsil: '',
        village: '',
        keywords: '',
        cropMainCat: '',
        crop: '',
        startDate: '',
        endDate: '',
    };
    UsersQuery = firestore.collection("Userinfo").orderBy("date", "desc");
    getAllUsers();
}



async function ExportData() {
    try {
        const ExcelJS = window.ExcelJS;

        const workbook = new ExcelJS.Workbook();
        const worksheet = workbook.addWorksheet('Data');

        document.getElementById('GenerateReport').innerHTML = `<i class="fas fa-spinner fa-spin fa-sm"></i> Generating Report...`;

        // Get each row data
        let rows = document.getElementsByTagName('tr');
        let dataRows = [];

        for (let i = 0; i < rows.length; i++) {
            let cols = rows[i].querySelectorAll('td,th');
            let rowData = [];

            for (let j = 0; j < cols.length; j++) {
                rowData.push(cols[j].innerText);
            }

            dataRows.push(rowData);
        }

        if (dataRows.length === 0) {
            console.error('No data to export.');
            return;
        }

        // Assuming the first row contains headers
        const headers = dataRows.shift(); // Remove and store the headers

        worksheet.addRow(headers); // Add headers to the worksheet

        // Add each row of data to the worksheet, skipping the header row
        dataRows.forEach((rowData, index) => {
            if (index !== 10 && index !== 11 && index !== 12) {
                worksheet.addRow(rowData);
            }
        });

        const fileName = `Exported Data.xlsx`;
        const buffer = await workbook.xlsx.writeBuffer();

        const blob = new Blob([buffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        a.click();

        document.getElementById('GenerateReport').innerHTML = `<i class="fas fa-download fa-sm text-white-50"></i> Generate Report`;

        window.URL.revokeObjectURL(url);
    } catch (error) {
        console.error('Error exporting data:', error);
    }
}


function showprofile(params) {
    console.log(params)
    localStorage.setItem('userDocId', params);
    console.log("UserdocID", localStorage.getItem('userDocId'));

    window.location.href = "../userProfile.html";

}
